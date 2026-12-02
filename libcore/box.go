package libcore

import (
	"context"
	"errors"
	"fmt"
	"io"
	"libcore/internal/device"
	"libcore/internal/protect"
	"log"
	"runtime"
	"runtime/debug"
	"strings"
	"sync"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/experimental/v2rayapi"

	box "github.com/sagernet/sing-box"
	"github.com/sagernet/sing-box/common/dialer"
	"github.com/sagernet/sing-box/constant"
	"github.com/sagernet/sing-box/option"
	"github.com/sagernet/sing/service"
	"github.com/sagernet/sing/service/pause"
)

func init() {
	dialer.DoNotSelectInterface = true
}

var (
	mainInstanceMu sync.RWMutex
	mainInstance   *BoxInstance
)

func getMainInstance() *BoxInstance {
	mainInstanceMu.RLock()
	defer mainInstanceMu.RUnlock()
	return mainInstance
}

func VersionBox() string {
	version := []string{
		"sing-box: " + constant.Version,
		runtime.Version() + "@" + runtime.GOOS + "/" + runtime.GOARCH,
	}

	var tags string
	debugInfo, loaded := debug.ReadBuildInfo()
	if loaded {
		for _, setting := range debugInfo.Settings {
			switch setting.Key {
			case "-tags":
				tags = setting.Value
			}
		}
	}

	if tags != "" {
		version = append(version, tags)
	}

	return strings.Join(version, "\n")
}

func ResetAllConnections(system bool) {
	if system {
		if inst := getMainInstance(); inst != nil && inst.instance != nil {
			inst.instance.Network().ResetNetwork(context.Background())
		}
		log.Println("Reset system connections done")
	} else {
		log.Println("TODO: Reset user connections")
	}
}

type BoxInstance struct {
	access sync.Mutex

	instance *box.Box
	cancel   context.CancelFunc
	state    int

	v2api        *v2rayapi.StatsService
	selector     *appSelector
	pauseManager pause.Manager
}

func NewSingBoxInstance(config string, localTransport LocalDNSTransport) (b *BoxInstance, err error) {
	defer device.DeferPanicToError("NewSingBoxInstance", func(err_ error) { err = err_ })

	// create box context
	ctx, cancel := context.WithCancel(context.Background())
	ctx = box.Context(ctx,
		arcaenboxAndroidInboundRegistry(), arcaenboxAndroidOutboundRegistry(), arcaenboxAndroidEndpointRegistry(),
		arcaenboxAndroidDNSTransportRegistry(localTransport), arcaenboxAndroidServiceRegistry(), arcaenboxAndroidCertificateRegistry(),
	)
	ctx = service.ContextWithDefaultRegistry(ctx)
	service.MustRegister[adapter.PlatformInterface](ctx, boxPlatformInterfaceInstance)

	// parse options
	var options option.Options
	content, err := migrateConfig(config)
	if err == nil {
		err = options.UnmarshalJSONContext(ctx, content)
	}
	if err != nil {
		cancel()
		return nil, fmt.Errorf("decode config: %v", err)
	}

	// create box
	instance, err := box.New(box.Options{
		Options:           options,
		Context:           ctx,
		PlatformLogWriter: boxPlatformLogWriter,
	})
	if err != nil {
		cancel()
		return nil, fmt.Errorf("create service: %v", err)
	}

	b = &BoxInstance{
		instance:     instance,
		cancel:       cancel,
		pauseManager: service.FromContext[pause.Manager](ctx),
	}

	// selector
	if proxy, ok := b.instance.Outbound().Outbound("proxy"); ok {
		if selector, ok := proxy.(*appSelector); ok {
			b.selector = selector
		}
	}

	return b, nil
}

func (b *BoxInstance) Start() (err error) {
	b.access.Lock()
	defer b.access.Unlock()

	defer device.DeferPanicToError("box.Start", func(err_ error) { err = err_ })

	if b.state == 0 {
		b.state = 1
		return b.instance.Start()
	}
	return errors.New("already started")
}

func (b *BoxInstance) Close() (err error) {
	b.access.Lock()
	defer b.access.Unlock()

	defer device.DeferPanicToError("box.Close", func(err_ error) { err = err_ })

	// no double close
	if b.state == 2 {
		return nil
	}
	b.state = 2

	// clear main instance
	mainInstanceMu.Lock()
	clearedMain := mainInstance == b
	if clearedMain {
		mainInstance = nil
	}
	mainInstanceMu.Unlock()
	if clearedMain {
		goServeProtect(false)
	}

	// close box
	if b.cancel != nil {
		b.cancel()
	}
	if b.instance != nil {
		b.instance.Close()
	}

	return nil
}

func (b *BoxInstance) Sleep() {
	if b.pauseManager != nil {
		b.pauseManager.DevicePause()
	}
	// _ = b.instance.Router().ResetNetwork()
}

func (b *BoxInstance) Wake() {
	if b.pauseManager != nil {
		b.pauseManager.DeviceWake()
	}
}

func (b *BoxInstance) SetAsMain() error {
	mainInstanceMu.Lock()
	mainInstance = b
	mainInstanceMu.Unlock()
	return goServeProtect(true)
}

func (b *BoxInstance) SetV2rayStats(outbounds string) {
	b.access.Lock()
	defer b.access.Unlock()
	if b.v2api != nil {
		log.Println("duplicate call of SetV2rayStats")
		return
	}
	b.v2api = v2rayapi.NewStatsService(option.V2RayStatsServiceOptions{
		Enabled:   true,
		Outbounds: strings.Split(outbounds, "\n"),
	})
	b.instance.Router().AppendTracker(b.v2api)
}

func (b *BoxInstance) QueryStats(tag, direct string) int64 {
	if b.v2api == nil {
		return 0
	}
	response, err := b.v2api.QueryStats(context.Background(), &v2rayapi.QueryStatsRequest{
		Patterns: []string{fmt.Sprintf("outbound>>>%s>>>traffic>>>%s", tag, direct)},
	})
	if err != nil || response == nil || len(response.Stat) == 0 || response.Stat[0] == nil {
		return 0
	}
	return response.Stat[0].Value
}

func (b *BoxInstance) SelectOutbound(tag string) bool {
	if b.selector != nil {
		return b.selector.SelectOutbound(tag)
	}
	return false
}

func UrlTestWithMode(i *BoxInstance, link string, timeout int32, unified bool) (latency int32, err error) {
	defer device.DeferPanicToError("box.UrlTest", func(err_ error) { err = err_ })
	var inst *box.Box
	if i != nil {
		inst = i.instance
	} else if cur := getMainInstance(); cur != nil {
		inst = cur.instance
	}
	client := newProxyHTTPClient(inst)
	defer client.CloseIdleConnections()
	if unified {
		// Warm up connection & TLS handshake first, then measure steady-state RTT
		if _, err = httpUrlTest(client, link, timeout); err != nil {
			return 0, err
		}
	}
	return httpUrlTest(client, link, timeout)
}

var (
	protectMu     sync.Mutex
	protectCloser io.Closer
)

func goServeProtect(start bool) error {
	protectMu.Lock()
	defer protectMu.Unlock()
	if protectCloser != nil {
		protectCloser.Close()
		protectCloser = nil
	}
	if start {
		var err error
		protectCloser, err = protect.Serve("protect_path", func(fd int) error {
			return intfBox.AutoDetectInterfaceControl(int32(fd))
		})
		return err
	}
	return nil
}
