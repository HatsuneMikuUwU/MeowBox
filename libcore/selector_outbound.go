package libcore

import (
	"context"
	"errors"

	"github.com/sagernet/sing-box/adapter"
	adapteroutbound "github.com/sagernet/sing-box/adapter/outbound"
	"github.com/sagernet/sing-box/constant"
	"github.com/sagernet/sing-box/log"
	"github.com/sagernet/sing-box/option"
	"github.com/sagernet/sing-box/protocol/group"
)

type appSelector struct {
	*group.Selector
}

func (s *appSelector) SelectOutbound(tag string) bool {
	previous := s.Selector.Selected("tcp")
	if !s.Selector.SelectOutbound(tag) {
		return false
	}
	if previous != nil && previous.Tag() == tag {
		return true
	}
	if intfNB4A != nil {
		intfNB4A.Selector_OnProxySelected(s.Selector.Tag(), tag)
	}
	return true
}

func registerAppSelector(registry *adapteroutbound.Registry) {
	adapteroutbound.Register[option.SelectorOutboundOptions](registry, constant.TypeSelector,
		func(ctx context.Context, router adapter.Router, logger log.ContextLogger, tag string, options option.SelectorOutboundOptions) (adapter.Outbound, error) {
			created, err := group.NewSelector(ctx, router, logger, tag, options)
			if err != nil {
				return nil, err
			}
			selector, ok := created.(*group.Selector)
			if !ok {
				return nil, errors.New("sing-box selector constructor returned an unexpected outbound")
			}
			return &appSelector{Selector: selector}, nil
		})
}
