package libcore

import (
	"context"
	"errors"
	"net"
	"net/http"

	box "github.com/sagernet/sing-box"
	"github.com/sagernet/sing/common/metadata"
)

// newProxyHTTPClient keeps utility requests on the active sing-box outbound.
// The 1.15 alpha removed the old boxapi helper; the public outbound dialer is
// the supported seam for these HTTP-only probes.
func newProxyHTTPClient(instance *box.Box) *http.Client {
	transport := http.DefaultTransport.(*http.Transport).Clone()
	transport.Proxy = nil
	transport.ForceAttemptHTTP2 = true
	if instance != nil {
		transport.DialContext = func(ctx context.Context, network, address string) (net.Conn, error) {
			outbound := instance.Outbound().Default()
			if outbound == nil {
				return nil, errors.New("sing-box has no default outbound")
			}
			return outbound.DialContext(ctx, network, metadata.ParseSocksaddr(address))
		}
	}
	return &http.Client{Transport: transport}
}
