package libcore

var intfBox BoxPlatformInterface
var intfNB4A NB4AInterface

var useProcfs bool
var isBgProcess bool

type NB4AInterface interface {
	UseOfficialAssets() bool
	Selector_OnProxySelected(selectorTag string, tag string)
}

type BoxPlatformInterface interface {
	AutoDetectInterfaceControl(fd int32) error
	OpenTun(singTunOptionsJson, tunPlatformOptionsJson string) (int, error)
	UseProcFS() bool
	FindConnectionOwner(ipProtocol int32, sourceAddress string, sourcePort int32, destinationAddress string, destinationPort int32) (int32, error)
	PackageNameByUid(uid int32) (string, error)
	UIDByPackageName(packageName string) (int32, error)
	WIFIState() string
	UsePlatformAutoRedirect() bool
	CreateAutoRedirect(options []byte, handler AutoRedirectHandler) (AutoRedirectSession, error)
}

type AutoRedirectHandler interface {
	JudgeFlow(ipProtocol int32, sourceAddress string, sourcePort int32, destinationAddress string, destinationPort int32, firstPacket []byte) (int32, error)
	RedirectListenerFileDescriptor() (int32, error)
	RouteAddressSetFileDescriptor() (int32, error)
	WriteLog(level int32, message string)
}

type AutoRedirectSession interface {
	Close() error
	UpdateRouteAddressSet() error
}
