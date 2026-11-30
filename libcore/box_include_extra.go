package libcore

import (
	"libcore/plugin/awg"
	"libcore/plugin/byedpi"
	"libcore/plugin/juicity"
	"libcore/plugin/masterdnsvpn"
	"libcore/plugin/trusttunnel"

	"github.com/sagernet/sing-box/adapter/endpoint"
	"github.com/sagernet/sing-box/adapter/outbound"
	C "github.com/sagernet/sing-box/constant"
	"github.com/sagernet/sing-box/dns"
	"github.com/sagernet/sing-box/dns/transport/mdns"
	"github.com/sagernet/sing-box/option"
	"github.com/sagernet/sing-box/protocol/masque"
	"github.com/sagernet/sing-box/protocol/openconnect"
	"github.com/sagernet/sing-box/protocol/openvpn"
	"github.com/sagernet/sing-box/protocol/snell"
	"github.com/sagernet/sing-box/protocol/tailscale"
)

func registerPreviewOutbounds(registry *outbound.Registry) {
	snell.RegisterOutbound(registry)
	tailscale.RegisterTailcatOutbound(registry)
	byedpi.RegisterOutbound(registry)
	juicity.RegisterOutbound(registry)
	masterdnsvpn.RegisterOutbound(registry)
	trusttunnel.RegisterOutbound(registry)
	registerNaiveOutbound(registry)
}

func registerPreviewEndpoints(registry *endpoint.Registry) {
	awg.RegisterEndpoint(registry)
	masque.RegisterEndpoint(registry)
	tailscale.RegisterEndpoint(registry)
	endpoint.Register[option.OpenVPNClientEndpointOptions](registry, C.TypeOpenVPNClient, openvpn.NewClientEndpoint)
	openconnect.RegisterEndpoint(registry)
}

func registerPreviewDNSTransports(registry *dns.TransportRegistry) {
	mdns.RegisterTransport(registry)
	tailscale.RegistryTransport(registry)
	openvpn.RegisterDNSTransport(registry)
	openconnect.RegisterDNSTransport(registry)
}
