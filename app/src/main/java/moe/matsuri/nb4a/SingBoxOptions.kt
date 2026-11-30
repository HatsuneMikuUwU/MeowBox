package moe.matsuri.nb4a

import moe.matsuri.nb4a.utils.JsonName
import moe.matsuri.nb4a.utils.JsonUtil

class SingBoxOptions {

    open class SingBoxOption {
        @Transient
        @JvmField
        var _hack_config_map: MutableMap<String, Any?> = HashMap()

        @Transient
        @JvmField
        var _hack_custom_config: String? = null

        open fun asMap(): MutableMap<String, Any?> = JsonUtil.singBoxOptionToMap(this)
    }

    class CustomSingBoxOption(
        @Transient
        @JvmField
        var config: String? = null,
    ) : SingBoxOption() {
        fun getBasicMap(): MutableMap<String, Any?> = JsonUtil.parseToMap(config)
    }

    open class User {
        @JvmField var username: String? = null
        @JvmField var password: String? = null
    }

    open class MyOptions : SingBoxOption() {
        @JvmField var log: LogOptions? = null
        @JvmField var dns: DNSOptions? = null
        @JvmField var ntp: NTPOptions? = null
        @JvmField var inbounds: MutableList<Inbound>? = null
        @JvmField var outbounds: MutableList<SingBoxOption>? = null
        @JvmField var endpoints: List<SingBoxOption>? = null
        @JvmField var route: RouteOptions? = null
        @JvmField var experimental: ExperimentalOptions? = null
    }

    open class ClashAPIOptions : SingBoxOption() {
        @JvmField var external_controller: String? = null
        @JvmField var external_ui: String? = null
        @JvmField var external_ui_download_url: String? = null
        @JvmField var external_ui_download_detour: String? = null
        @JvmField var secret: String? = null
        @JvmField var default_mode: String? = null
    }

    open class SelectorOutboundOptions : SingBoxOption() {
        @JvmField var outbounds: MutableList<String>? = null
        @JsonName("default")
        @JvmField var default_: String? = null
    }

    open class URLTestOutboundOptions : SingBoxOption() {
        @JvmField var outbounds: MutableList<String>? = null
        @JvmField var url: String? = null
        @JvmField var interval: Long? = null
        @JvmField var tolerance: Int? = null
    }

    open class Options : SingBoxOption() {
        @JvmField var `$schema`: String? = null
        @JvmField var log: LogOptions? = null
        @JvmField var dns: DNSOptions? = null
        @JvmField var ntp: NTPOptions? = null
        @JvmField var inbounds: MutableList<Inbound>? = null
        @JvmField var outbounds: MutableList<Outbound>? = null
        @JvmField var route: RouteOptions? = null
        @JvmField var experimental: ExperimentalOptions? = null
    }

    open class LogOptions : SingBoxOption() {
        @JvmField var disabled: Boolean? = null
        @JvmField var level: String? = null
        @JvmField var output: String? = null
        @JvmField var timestamp: Boolean? = null
    }

    open class DebugOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var gc_percent: Int? = null
        @JvmField var max_stack: Int? = null
        @JvmField var max_threads: Int? = null
        @JvmField var panic_on_fault: Boolean? = null
        @JvmField var trace_back: String? = null
        @JvmField var memory_limit: Long? = null
        @JvmField var oom_killer: Boolean? = null
    }

    open class DirectInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var network: String? = null
        @JvmField var override_address: String? = null
        @JvmField var override_port: Int? = null
    }

    open class DirectOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var override_address: String? = null
        @JvmField var override_port: Int? = null
        @JvmField var proxy_protocol: Int? = null
    }

    open class DNSOptions : SingBoxOption() {
        @JvmField var servers: MutableList<DNSServerOptions>? = null
        @JvmField var rules: MutableList<DNSRule>? = null
        @JsonName("final")
        @JvmField var final_: String? = null
        @JvmField var reverse_mapping: Boolean? = null
        @JvmField var fakeip: DNSFakeIPOptions? = null
        @JvmField var strategy: String? = null
        @JvmField var disable_cache: Boolean? = null
        @JvmField var disable_expire: Boolean? = null
        @JvmField var independent_cache: Boolean? = null
        @JvmField var cache_capacity: Int? = null
        @JvmField var client_subnet: String? = null
        @JvmField var optimistic: OptimisticDNSOptions? = null
        @JvmField var timeout: String? = null
    }

    open class DNSServerOptions : SingBoxOption() {
        @JvmField var tag: String? = null
        @JvmField var address: String? = null
        @JvmField var address_resolver: String? = null
        @JvmField var address_strategy: String? = null
        @JvmField var address_fallback_delay: Long? = null
        @JvmField var strategy: String? = null
        @JvmField var detour: String? = null
    }

    open class DNSClientOptions : SingBoxOption() {
        @JvmField var strategy: String? = null
        @JvmField var disable_cache: Boolean? = null
        @JvmField var disable_expire: Boolean? = null
        @JvmField var independent_cache: Boolean? = null
    }

    open class DNSFakeIPOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var inet4_range: String? = null
        @JvmField var inet6_range: String? = null
    }

    open class ExperimentalOptions : SingBoxOption() {
        @JvmField var clash_api: ClashAPIOptions? = null
        @JvmField var v2ray_api: V2RayAPIOptions? = null
        @JvmField var cache_file: CacheFile? = null
        @JvmField var debug: DebugOptions? = null
    }

    open class CacheFile : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var store_fakeip: Boolean? = null
        @JvmField var path: String? = null
        @JvmField var cache_id: String? = null
    }

    open class HysteriaInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var up: String? = null
        @JvmField var up_mbps: Int? = null
        @JvmField var down: String? = null
        @JvmField var down_mbps: Int? = null
        @JvmField var obfs: String? = null
        @JvmField var users: List<HysteriaUser>? = null
        @JvmField var recv_window_conn: Long? = null
        @JvmField var recv_window_client: Long? = null
        @JvmField var max_conn_client: Int? = null
        @JvmField var disable_mtu_discovery: Boolean? = null
        @JvmField var tls: InboundTLSOptions? = null
    }

    open class HysteriaUser : SingBoxOption() {
        @JvmField var name: String? = null
        @JvmField var auth: String? = null
        @JvmField var auth_str: String? = null
    }

    open class HysteriaOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var up: String? = null
        @JvmField var up_mbps: Int? = null
        @JvmField var down: String? = null
        @JvmField var down_mbps: Int? = null
        @JvmField var obfs: String? = null
        @JvmField var auth: String? = null
        @JvmField var auth_str: String? = null
        @JvmField var recv_window_conn: Long? = null
        @JvmField var recv_window: Long? = null
        @JvmField var disable_mtu_discovery: Boolean? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var server_ports: List<String>? = null
        @JvmField var hop_interval: String? = null
    }

    open class Hysteria2InboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var up_mbps: Int? = null
        @JvmField var down_mbps: Int? = null
        @JvmField var obfs: Hysteria2Obfs? = null
        @JvmField var users: List<Hysteria2User>? = null
        @JvmField var ignore_client_bandwidth: Boolean? = null
        @JvmField var tls: InboundTLSOptions? = null
        @JvmField var masquerade: String? = null
    }

    open class Hysteria2Obfs : SingBoxOption() {
        @JvmField var type: String? = null
        @JvmField var password: String? = null
    }

    open class Hysteria2User : SingBoxOption() {
        @JvmField var name: String? = null
        @JvmField var password: String? = null
    }

    open class Hysteria2OutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var up_mbps: Int? = null
        @JvmField var down_mbps: Int? = null
        @JvmField var obfs: Hysteria2Obfs? = null
        @JvmField var password: String? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var server_ports: List<String>? = null
        @JvmField var hop_interval: String? = null
    }

    open class Inbound : SingBoxOption() {
        @JvmField var type: String? = null
        @JvmField var tag: String? = null
    }

    open class InboundOptions : SingBoxOption() {
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
    }

    open class ListenOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
    }

    open class NaiveInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<User>? = null
        @JvmField var network: String? = null
        @JvmField var tls: InboundTLSOptions? = null
    }

    open class NTPOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var interval: Long? = null
        @JvmField var write_to_system: Boolean? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
    }

    open class Outbound : SingBoxOption() {
        @JvmField var type: String? = null
        @JvmField var tag: String? = null
    }

    open class Fragment : SingBoxOption() {
        @JvmField var length: String? = null
        @JvmField var interval: String? = null
    }

    open class DialerOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var bind_address_no_port: Boolean? = null
        @JvmField var disable_tcp_keep_alive: Boolean? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var fallback_network_type: List<String>? = null
        @JvmField var netns: String? = null
        @JvmField var network_strategy: String? = null
        @JvmField var network_type: List<String>? = null
        @JvmField var tcp_keep_alive: String? = null
        @JvmField var tcp_keep_alive_interval: String? = null
    }

    open class ServerOptions : SingBoxOption() {
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
    }

    open class MultiplexOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var protocol: String? = null
        @JvmField var max_connections: Int? = null
        @JvmField var min_streams: Int? = null
        @JvmField var max_streams: Int? = null
        @JvmField var padding: Boolean? = null
        @JvmField var brutal: BrutalOptions? = null
    }

    open class BrutalOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var up_mbps: Int? = null
        @JvmField var down_mbps: Int? = null
    }

    open class OnDemandOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var rules: MutableList<OnDemandRule>? = null
    }

    open class OnDemandRule : SingBoxOption() {
        @JvmField var action: String? = null
        @JvmField var dns_search_domain_match: List<String>? = null
        @JvmField var dns_server_address_match: List<String>? = null
        @JvmField var interface_type_match: String? = null
        @JvmField var ssid_match: List<String>? = null
        @JvmField var probe_url: String? = null
    }

    open class RedirectInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
    }

    open class TProxyInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var network: String? = null
    }

    open class RouteOptions : SingBoxOption() {
        @JvmField var rules: MutableList<Rule>? = null
        @JvmField var rule_set: MutableList<RuleSet>? = null
        @JsonName("final")
        @JvmField var final_: String? = null
        @JvmField var find_process: Boolean? = null
        @JvmField var auto_detect_interface: Boolean? = null
        @JvmField var override_android_vpn: Boolean? = null
        @JvmField var default_interface: String? = null
        @JvmField var default_mark: Int? = null
        @JvmField var default_domain_resolver: Any? = null
        @JvmField var default_network_strategy: String? = null
        @JvmField var default_network_type: List<String>? = null
        @JvmField var default_fallback_network_type: List<String>? = null
        @JvmField var default_fallback_delay: String? = null
        @JvmField var default_http_client: String? = null
        @JvmField var dhcp_lease_files: List<String>? = null
        @JvmField var find_neighbor: Boolean? = null
    }

    open class Rule : SingBoxOption() {
        @JvmField var type: String? = null
    }

    open class RuleSet : SingBoxOption() {
        @JvmField var type: String? = null
        @JvmField var tag: String? = null
        @JvmField var format: String? = null
        @JvmField var path: String? = null
        @JvmField var url: String? = null
        @JvmField var update_interval: String? = null
    }

    open class DefaultRule : SingBoxOption() {
        @JvmField var inbound: List<String>? = null
        @JvmField var ip_version: Int? = null
        @JvmField var network: List<String>? = null
        @JvmField var auth_user: List<String>? = null
        @JvmField var protocol: List<String>? = null
        @JvmField var domain: MutableList<String>? = null
        @JvmField var domain_suffix: MutableList<String>? = null
        @JvmField var domain_keyword: MutableList<String>? = null
        @JvmField var domain_regex: MutableList<String>? = null
        @JvmField var source_ip_cidr: List<String>? = null
        @JvmField var ip_cidr: MutableList<String>? = null
        @JvmField var source_port: MutableList<Int>? = null
        @JvmField var source_port_range: MutableList<String>? = null
        @JvmField var port: MutableList<Int>? = null
        @JvmField var port_range: MutableList<String>? = null
        @JvmField var process_name: List<String>? = null
        @JvmField var process_path: List<String>? = null
        @JvmField var package_name: List<String>? = null
        @JvmField var user: List<String>? = null
        @JvmField var user_id: List<Int>? = null
        @JvmField var clash_mode: String? = null
        @JvmField var invert: Boolean? = null
        @JvmField var outbound: String? = null
    }

    open class DNSRule : SingBoxOption() {
        @JvmField var type: String? = null
    }

    open class DefaultDNSRule : SingBoxOption() {
        @JvmField var inbound: List<String>? = null
        @JvmField var ip_version: Int? = null
        @JvmField var query_type: List<String>? = null
        @JvmField var network: List<String>? = null
        @JvmField var auth_user: List<String>? = null
        @JvmField var protocol: List<String>? = null
        @JvmField var domain: MutableList<String>? = null
        @JvmField var domain_suffix: MutableList<String>? = null
        @JvmField var domain_keyword: MutableList<String>? = null
        @JvmField var domain_regex: MutableList<String>? = null
        @JvmField var geosite: List<String>? = null
        @JvmField var source_ip_cidr: List<String>? = null
        @JvmField var source_port: MutableList<Int>? = null
        @JvmField var source_port_range: MutableList<String>? = null
        @JvmField var port: MutableList<Int>? = null
        @JvmField var port_range: MutableList<String>? = null
        @JvmField var process_name: List<String>? = null
        @JvmField var process_path: List<String>? = null
        @JvmField var package_name: List<String>? = null
        @JvmField var user: List<String>? = null
        @JvmField var user_id: List<Int>? = null
        @JvmField var outbound: List<String>? = null
        @JvmField var clash_mode: String? = null
        @JvmField var invert: Boolean? = null
        @JvmField var server: String? = null
        @JvmField var disable_cache: Boolean? = null
        @JvmField var rewrite_ttl: Int? = null
    }

    open class ShadowsocksInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var network: String? = null
        @JvmField var method: String? = null
        @JvmField var password: String? = null
        @JvmField var users: List<ShadowsocksUser>? = null
        @JvmField var destinations: List<ShadowsocksDestination>? = null
    }

    open class ShadowsocksUser : SingBoxOption() {
        @JvmField var name: String? = null
        @JvmField var password: String? = null
    }

    open class ShadowsocksDestination : SingBoxOption() {
        @JvmField var name: String? = null
        @JvmField var password: String? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
    }

    open class ShadowsocksOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var method: String? = null
        @JvmField var password: String? = null
        @JvmField var plugin: String? = null
        @JvmField var plugin_opts: String? = null
        @JvmField var network: String? = null
        @JvmField var udp_over_tcp: UDPOverTCPOptions? = null
        @JvmField var multiplex: MultiplexOptions? = null
    }

    open class ShadowsocksROutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var method: String? = null
        @JvmField var password: String? = null
        @JvmField var obfs: String? = null
        @JvmField var obfs_param: String? = null
        @JvmField var protocol: String? = null
        @JvmField var protocol_param: String? = null
        @JvmField var network: String? = null
    }

    open class ShadowTLSInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var version: Int? = null
        @JvmField var password: String? = null
        @JvmField var users: List<ShadowTLSUser>? = null
        @JvmField var handshake: ShadowTLSHandshakeOptions? = null
        @JvmField var handshake_for_server_name: Map<String, ShadowTLSHandshakeOptions>? = null
        @JvmField var strict_mode: Boolean? = null
    }

    open class ShadowTLSUser : SingBoxOption() {
        @JvmField var name: String? = null
        @JvmField var password: String? = null
    }

    open class ShadowTLSHandshakeOptions : SingBoxOption() {
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
    }

    open class ShadowTLSOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var version: Int? = null
        @JvmField var password: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
    }

    open class SocksInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<User>? = null
    }

    open class HTTPMixedInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<User>? = null
        @JvmField var set_system_proxy: Boolean? = null
        @JvmField var tls: InboundTLSOptions? = null
    }

    open class SocksOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var version: String? = null
        @JvmField var username: String? = null
        @JvmField var password: String? = null
        @JvmField var network: String? = null
        @JvmField var udp_over_tcp: UDPOverTCPOptions? = null
    }

    open class HTTPOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var username: String? = null
        @JvmField var password: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var path: String? = null
        @JvmField var headers: MutableMap<String, String>? = null
    }

    open class SSHOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var user: String? = null
        @JvmField var password: String? = null
        @JvmField var private_key: String? = null
        @JvmField var private_key_path: String? = null
        @JvmField var private_key_passphrase: String? = null
        @JvmField var host_key: List<String>? = null
        @JvmField var host_key_algorithms: List<String>? = null
        @JvmField var client_version: String? = null
    }

    open class InboundTLSOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var server_name: String? = null
        @JvmField var insecure: Boolean? = null
        @JvmField var alpn: List<String>? = null
        @JvmField var min_version: String? = null
        @JvmField var max_version: String? = null
        @JvmField var cipher_suites: List<String>? = null
        @JvmField var certificate: List<String>? = null
        @JvmField var certificate_path: String? = null
        @JvmField var key: List<String>? = null
        @JvmField var key_path: String? = null
        @JvmField var acme: InboundACMEOptions? = null
        @JvmField var ech: InboundECHOptions? = null
        @JvmField var reality: InboundRealityOptions? = null
    }

    open class OutboundTLSOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var disable_sni: Boolean? = null
        @JvmField var server_name: String? = null
        @JvmField var insecure: Boolean? = null
        @JvmField var alpn: List<String>? = null
        @JvmField var min_version: String? = null
        @JvmField var max_version: String? = null
        @JvmField var cipher_suites: List<String>? = null
        @JvmField var certificate: String? = null
        @JvmField var certificate_path: String? = null
        @JvmField var ech: OutboundECHOptions? = null
        @JvmField var utls: OutboundUTLSOptions? = null
        @JvmField var reality: OutboundRealityOptions? = null
        @JvmField var certificate_public_key_sha256: List<String>? = null
        @JvmField var certificate_sha256: List<String>? = null
        @JvmField var client_certificate: List<String>? = null
        @JvmField var client_certificate_path: String? = null
        @JvmField var client_key: List<String>? = null
        @JvmField var client_key_path: String? = null
        @JvmField var curve_preferences: List<String>? = null
        @JvmField var engine: String? = null
        @JvmField var fragment: Boolean? = null
        @JvmField var fragment_fallback_delay: String? = null
        @JvmField var handshake_timeout: String? = null
        @JvmField var kernel_rx: Boolean? = null
        @JvmField var kernel_tx: Boolean? = null
        @JvmField var record_fragment: Boolean? = null
        @JvmField var spoof: String? = null
        @JvmField var spoof_method: String? = null
    }

    open class InboundRealityOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var handshake: InboundRealityHandshakeOptions? = null
        @JvmField var private_key: String? = null
        @JvmField var short_id: List<String>? = null
        @JvmField var max_time_difference: Long? = null
    }

    open class InboundRealityHandshakeOptions : SingBoxOption() {
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
    }

    open class InboundECHOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var key: List<String>? = null
        @JvmField var key_path: String? = null
    }

    open class Hysteria2Realm : SingBoxOption() {
        @JvmField var server_url: String? = null
        @JvmField var token: String? = null
        @JvmField var realm_id: String? = null
        @JvmField var stun_servers: List<String>? = null
        @JvmField var ip_version: Int? = null
    }

    open class OpenConnectTokenOptions : SingBoxOption() {
        @JvmField var mode: String? = null
        @JvmField var secret: String? = null
        @JvmField var secret_path: String? = null
        @JvmField var pin: String? = null
        @JvmField var password: String? = null
        @JvmField var device_id: String? = null
        @JvmField var counter: Long? = null
    }

    open class OpenConnectMobileOptions : SingBoxOption() {
        @JvmField var platform_version: String? = null
        @JvmField var device_type: String? = null
        @JvmField var device_unique_id: String? = null
    }

    open class OpenConnectCSDOptions : SingBoxOption() {
        @JvmField var wrapper_path: String? = null
    }

    open class OpenConnectHIPOptions : SingBoxOption() {
        @JvmField var wrapper_path: String? = null
    }

    open class OpenConnectTNCCOptions : SingBoxOption() {
        @JvmField var wrapper_path: String? = null
        @JvmField var device_id: String? = null
        @JvmField var user_agent: String? = null
        @JvmField var machine_identification_enabled: Boolean? = null
    }

    open class OpenConnectFortinetHostCheckOptions : SingBoxOption() {
        @JvmField var hostcheck: String? = null
        @JvmField var check_virtual_desktop: String? = null
    }

    open class OpenConnectFormEntryOptions : SingBoxOption() {
        @JvmField var form_id: String? = null
        @JvmField var submission_key: String? = null
        @JvmField var name: String? = null
        @JvmField var value: String? = null
        @JvmField var promote: Boolean? = null
    }

    open class OutboundECHOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var config: List<String>? = null
        @JvmField var config_path: String? = null
        @JvmField var query_server_name: String? = null
        @JvmField var pq_signature_schemes_enabled: Boolean? = null
        @JvmField var dynamic_record_sizing_disabled: Boolean? = null
    }

    open class OutboundUTLSOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var fingerprint: String? = null
    }

    open class OutboundRealityOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var public_key: String? = null
        @JvmField var short_id: String? = null
    }

    open class InboundACMEOptions : SingBoxOption() {
        @JvmField var domain: MutableList<String>? = null
        @JvmField var data_directory: String? = null
        @JvmField var default_server_name: String? = null
        @JvmField var email: String? = null
        @JvmField var provider: String? = null
        @JvmField var disable_http_challenge: Boolean? = null
        @JvmField var disable_tls_alpn_challenge: Boolean? = null
        @JvmField var alternative_http_port: Int? = null
        @JvmField var alternative_tls_port: Int? = null
        @JvmField var external_account: ACMEExternalAccountOptions? = null
    }

    open class ACMEExternalAccountOptions : SingBoxOption() {
        @JvmField var key_id: String? = null
        @JvmField var mac_key: String? = null
    }

    open class TorOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var executable_path: String? = null
        @JvmField var extra_args: List<String>? = null
        @JvmField var data_directory: String? = null
        @JvmField var torrc: Map<String, String>? = null
    }

    open class TrojanInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<TrojanUser>? = null
        @JvmField var tls: InboundTLSOptions? = null
        @JvmField var fallback: ServerOptions? = null
        @JvmField var fallback_for_alpn: Map<String, ServerOptions>? = null
        @JvmField var transport: V2RayTransportOptions? = null
    }

    open class TrojanUser : SingBoxOption() {
        @JvmField var name: String? = null
        @JvmField var password: String? = null
    }

    open class TrojanOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var password: String? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var multiplex: MultiplexOptions? = null
        @JvmField var transport: V2RayTransportOptions? = null
    }

    open class TUICInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<TUICUser>? = null
        @JvmField var congestion_control: String? = null
        @JvmField var auth_timeout: Long? = null
        @JvmField var zero_rtt_handshake: Boolean? = null
        @JvmField var heartbeat: Long? = null
        @JvmField var tls: InboundTLSOptions? = null
    }

    open class TUICUser : SingBoxOption() {
        @JvmField var name: String? = null
        @JvmField var uuid: String? = null
        @JvmField var password: String? = null
    }

    open class TUICOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var uuid: String? = null
        @JvmField var password: String? = null
        @JvmField var congestion_control: String? = null
        @JvmField var udp_relay_mode: String? = null
        @JvmField var udp_over_stream: Boolean? = null
        @JvmField var zero_rtt_handshake: Boolean? = null
        @JvmField var heartbeat: Long? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
    }

    open class TunInboundOptions : SingBoxOption() {
        @JvmField var interface_name: String? = null
        @JvmField var mtu: Int? = null
        @JvmField var inet4_address: List<String>? = null
        @JvmField var inet6_address: List<String>? = null
        @JvmField var auto_route: Boolean? = null
        @JvmField var strict_route: Boolean? = null
        @JvmField var inet4_route_address: List<String>? = null
        @JvmField var inet6_route_address: List<String>? = null
        @JvmField var include_interface: List<String>? = null
        @JvmField var exclude_interface: List<String>? = null
        @JvmField var include_uid: List<Int>? = null
        @JvmField var include_uid_range: List<String>? = null
        @JvmField var exclude_uid: List<Int>? = null
        @JvmField var exclude_uid_range: List<String>? = null
        @JvmField var include_android_user: List<Int>? = null
        @JvmField var include_package: List<String>? = null
        @JvmField var exclude_package: List<String>? = null
        @JvmField var endpoint_independent_nat: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var stack: String? = null
        @JvmField var platform: TunPlatformOptions? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
    }

    open class TunPlatformOptions : SingBoxOption() {
        @JvmField var http_proxy: HTTPProxyOptions? = null
    }

    open class HTTPProxyOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var bypass_domain: List<String>? = null
    }

    open class UDPOverTCPOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var version: Int? = null
    }

    open class V2RayAPIOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var stats: V2RayStatsServiceOptions? = null
    }

    open class V2RayStatsServiceOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var inbounds: MutableList<String>? = null
        @JvmField var outbounds: MutableList<String>? = null
        @JvmField var users: List<String>? = null
    }

    open class V2RayTransportOptions : SingBoxOption() {
        @JvmField var type: String? = null
    }

    open class V2RayHTTPOptions : SingBoxOption() {
        @JvmField var host: List<String>? = null
        @JvmField var path: String? = null
        @JvmField var method: String? = null
        @JvmField var headers: MutableMap<String, String>? = null
        @JvmField var idle_timeout: Long? = null
        @JvmField var ping_timeout: Long? = null
    }

    open class V2RayWebsocketOptions : SingBoxOption() {
        @JvmField var path: String? = null
        @JvmField var headers: MutableMap<String, String>? = null
        @JvmField var max_early_data: Int? = null
        @JvmField var early_data_header_name: String? = null
    }

    open class V2RayGRPCOptions : SingBoxOption() {
        @JvmField var service_name: String? = null
        @JvmField var idle_timeout: Long? = null
        @JvmField var ping_timeout: Long? = null
        @JvmField var permit_without_stream: Boolean? = null
    }

    open class V2RayHTTPUpgradeOptions : SingBoxOption() {
        @JvmField var host: String? = null
        @JvmField var path: String? = null
        @JvmField var headers: MutableMap<String, String>? = null
    }

    open class VLESSInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<VLESSUser>? = null
        @JvmField var tls: InboundTLSOptions? = null
        @JvmField var transport: V2RayTransportOptions? = null
    }

    open class VLESSUser : SingBoxOption() {
        @JvmField var name: String? = null
        @JvmField var uuid: String? = null
        @JvmField var flow: String? = null
    }

    open class VLESSOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var uuid: String? = null
        @JvmField var flow: String? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var multiplex: MultiplexOptions? = null
        @JvmField var transport: V2RayTransportOptions? = null
        @JvmField var packet_encoding: String? = null
    }

    open class VMessInboundOptions : SingBoxOption() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<VMessUser>? = null
        @JvmField var tls: InboundTLSOptions? = null
        @JvmField var transport: V2RayTransportOptions? = null
    }

    open class VMessUser : SingBoxOption() {
        @JvmField var name: String? = null
        @JvmField var uuid: String? = null
        @JvmField var alterId: Int? = null
    }

    open class VMessOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var uuid: String? = null
        @JvmField var security: String? = null
        @JvmField var alter_id: Int? = null
        @JvmField var global_padding: Boolean? = null
        @JvmField var authenticated_length: Boolean? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var packet_encoding: String? = null
        @JvmField var multiplex: MultiplexOptions? = null
        @JvmField var transport: V2RayTransportOptions? = null
    }

    open class WireGuardOutboundOptions : SingBoxOption() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var system_interface: Boolean? = null
        @JvmField var interface_name: String? = null
        @JvmField var local_address: List<String>? = null
        @JvmField var private_key: String? = null
        @JvmField var peers: List<WireGuardPeer>? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var peer_public_key: String? = null
        @JvmField var pre_shared_key: String? = null
        @JvmField var reserved: String? = null
        @JvmField var workers: Int? = null
        @JvmField var mtu: Int? = null
        @JvmField var network: String? = null
    }

    open class WireGuardPeer : SingBoxOption() {
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var public_key: String? = null
        @JvmField var pre_shared_key: String? = null
        @JvmField var allowed_ips: List<String>? = null
        @JvmField var reserved: String? = null
    }

    open class Inbound_TunOptions : Inbound() {
        @JvmField var interface_name: String? = null
        @JvmField var mtu: Int? = null
        @JvmField var inet4_address: List<String>? = null
        @JvmField var inet6_address: List<String>? = null
        @JvmField var auto_route: Boolean? = null
        @JvmField var strict_route: Boolean? = null
        @JvmField var inet4_route_address: List<String>? = null
        @JvmField var inet6_route_address: List<String>? = null
        @JvmField var include_interface: List<String>? = null
        @JvmField var exclude_interface: List<String>? = null
        @JvmField var include_uid: List<Int>? = null
        @JvmField var include_uid_range: List<String>? = null
        @JvmField var exclude_uid: List<Int>? = null
        @JvmField var exclude_uid_range: List<String>? = null
        @JvmField var include_android_user: List<Int>? = null
        @JvmField var include_package: List<String>? = null
        @JvmField var exclude_package: List<String>? = null
        @JvmField var endpoint_independent_nat: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var stack: String? = null
        @JvmField var platform: TunPlatformOptions? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var address: List<String>? = null
        @JvmField var dns_mode: String? = null
        @JvmField var dns_address: List<String>? = null
        @JvmField var gso: Boolean? = null
        @JvmField var udp_mapping: Boolean? = null
        @JvmField var udp_filtering: String? = null
        @JvmField var udp_nat_max: Int? = null
        @JvmField var udp_disable_domain_unmapping: Boolean? = null
        @JvmField var route_address: List<String>? = null
        @JvmField var route_exclude_address: List<String>? = null
        @JvmField var route_address_set: List<String>? = null
        @JvmField var route_exclude_address_set: List<String>? = null
        @JvmField var loopback_address: List<String>? = null
        @JvmField var multi_queue: Boolean? = null
        @JvmField var auto_redirect: Boolean? = null
    }

    open class Inbound_RedirectOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
    }

    open class Inbound_TProxyOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var network: String? = null
    }

    open class Inbound_DirectOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var network: String? = null
        @JvmField var override_address: String? = null
        @JvmField var override_port: Int? = null
    }

    open class Inbound_SocksOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<User>? = null
    }

    open class Inbound_HTTPOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<User>? = null
        @JvmField var set_system_proxy: Boolean? = null
        @JvmField var tls: InboundTLSOptions? = null
    }

    open class Inbound_MixedOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<User>? = null
        @JvmField var set_system_proxy: Boolean? = null
        @JvmField var tls: InboundTLSOptions? = null
    }

    open class Inbound_ShadowsocksOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var network: String? = null
        @JvmField var method: String? = null
        @JvmField var password: String? = null
        @JvmField var users: List<ShadowsocksUser>? = null
        @JvmField var destinations: List<ShadowsocksDestination>? = null
    }

    open class Inbound_VMessOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<VMessUser>? = null
        @JvmField var tls: InboundTLSOptions? = null
        @JvmField var transport: V2RayTransportOptions? = null
    }

    open class Inbound_TrojanOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<TrojanUser>? = null
        @JvmField var tls: InboundTLSOptions? = null
        @JvmField var fallback: ServerOptions? = null
        @JvmField var fallback_for_alpn: Map<String, ServerOptions>? = null
        @JvmField var transport: V2RayTransportOptions? = null
    }

    open class Inbound_NaiveOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<User>? = null
        @JvmField var network: String? = null
        @JvmField var tls: InboundTLSOptions? = null
    }

    open class Inbound_HysteriaOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var up: String? = null
        @JvmField var up_mbps: Int? = null
        @JvmField var down: String? = null
        @JvmField var down_mbps: Int? = null
        @JvmField var obfs: String? = null
        @JvmField var users: List<HysteriaUser>? = null
        @JvmField var recv_window_conn: Long? = null
        @JvmField var recv_window_client: Long? = null
        @JvmField var max_conn_client: Int? = null
        @JvmField var disable_mtu_discovery: Boolean? = null
        @JvmField var tls: InboundTLSOptions? = null
    }

    open class Inbound_ShadowTLSOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var version: Int? = null
        @JvmField var password: String? = null
        @JvmField var users: List<ShadowTLSUser>? = null
        @JvmField var handshake: ShadowTLSHandshakeOptions? = null
        @JvmField var handshake_for_server_name: Map<String, ShadowTLSHandshakeOptions>? = null
        @JvmField var strict_mode: Boolean? = null
    }

    open class Inbound_VLESSOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<VLESSUser>? = null
        @JvmField var tls: InboundTLSOptions? = null
        @JvmField var transport: V2RayTransportOptions? = null
    }

    open class Inbound_TUICOptions : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var users: List<TUICUser>? = null
        @JvmField var congestion_control: String? = null
        @JvmField var auth_timeout: Long? = null
        @JvmField var zero_rtt_handshake: Boolean? = null
        @JvmField var heartbeat: Long? = null
        @JvmField var tls: InboundTLSOptions? = null
    }

    open class Inbound_Hysteria2Options : Inbound() {
        @JvmField var listen: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var udp_timeout: Long? = null
        @JvmField var proxy_protocol: Boolean? = null
        @JvmField var proxy_protocol_accept_no_header: Boolean? = null
        @JvmField var detour: String? = null
        @JvmField var sniff: Boolean? = null
        @JvmField var sniff_override_destination: Boolean? = null
        @JvmField var sniff_timeout: Long? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var up_mbps: Int? = null
        @JvmField var down_mbps: Int? = null
        @JvmField var obfs: Hysteria2Obfs? = null
        @JvmField var users: List<Hysteria2User>? = null
        @JvmField var ignore_client_bandwidth: Boolean? = null
        @JvmField var tls: InboundTLSOptions? = null
        @JvmField var masquerade: String? = null
    }

    open class Outbound_DirectOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var override_address: String? = null
        @JvmField var override_port: Int? = null
        @JvmField var proxy_protocol: Int? = null
    }

    open class Outbound_SocksOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var version: String? = null
        @JvmField var username: String? = null
        @JvmField var password: String? = null
        @JvmField var network: String? = null
        @JvmField var udp_over_tcp: UDPOverTCPOptions? = null
    }

    open class Outbound_HTTPOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var username: String? = null
        @JvmField var password: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var path: String? = null
        @JvmField var headers: MutableMap<String, String>? = null
    }

    open class Outbound_ShadowsocksOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var method: String? = null
        @JvmField var password: String? = null
        @JvmField var plugin: String? = null
        @JvmField var plugin_opts: String? = null
        @JvmField var network: String? = null
        @JvmField var udp_over_tcp: UDPOverTCPOptions? = null
        @JvmField var multiplex: MultiplexOptions? = null
    }

    open class Outbound_VMessOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var uuid: String? = null
        @JvmField var security: String? = null
        @JvmField var alter_id: Int? = null
        @JvmField var global_padding: Boolean? = null
        @JvmField var authenticated_length: Boolean? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var packet_encoding: String? = null
        @JvmField var multiplex: MultiplexOptions? = null
        @JvmField var transport: V2RayTransportOptions? = null
    }

    open class Outbound_TrojanOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var password: String? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var multiplex: MultiplexOptions? = null
        @JvmField var transport: V2RayTransportOptions? = null
    }

    open class Outbound_WireGuardOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var system_interface: Boolean? = null
        @JvmField var interface_name: String? = null
        @JvmField var local_address: List<String>? = null
        @JvmField var private_key: String? = null
        @JvmField var peers: List<WireGuardPeer>? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var peer_public_key: String? = null
        @JvmField var pre_shared_key: String? = null
        @JvmField var reserved: String? = null
        @JvmField var workers: Int? = null
        @JvmField var mtu: Int? = null
        @JvmField var network: String? = null
        @JvmField var listen_port: Int? = null
        @JvmField var udp_timeout: String? = null
        @JvmField var udp_mapping: String? = null
        @JvmField var udp_filtering: String? = null
        @JvmField var udp_nat_max: Int? = null
        @JvmField var on_demand: Boolean? = null
    }

    open class AwgEndpointOptions : SingBoxOption() {
        @JvmField var type: String? = null
        @JvmField var tag: String? = null
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var useIntegratedTun: Boolean? = null
        @JvmField var address: List<String>? = null
        @JvmField var private_key: String? = null
        @JvmField var mtu: Int? = null
        @JvmField var listen_port: Int? = null
        @JvmField var jc: Int? = null
        @JvmField var jmin: Int? = null
        @JvmField var jmax: Int? = null
        @JvmField var s1: Int? = null
        @JvmField var s2: Int? = null
        @JvmField var h1: String? = null
        @JvmField var h2: String? = null
        @JvmField var h3: String? = null
        @JvmField var h4: String? = null
        @JvmField var i1: String? = null
        @JvmField var i2: String? = null
        @JvmField var i3: String? = null
        @JvmField var i4: String? = null
        @JvmField var i5: String? = null
        @JvmField var s3: Int? = null
        @JvmField var s4: Int? = null
        @JvmField var header_protection_key: String? = null
        @JvmField var content_padding_addition: String? = null
        @JvmField var rekey_after_time: String? = null
        @JvmField var rekey_timeout: String? = null
        @JvmField var reject_after_time: String? = null
        @JvmField var keepalive_timeout: String? = null
        @JvmField var max_handshake_attempts: String? = null
        @JvmField var random_trailers: Boolean? = null
        @JvmField var disable_cookies: Boolean? = null
        @JvmField var peers: List<AwgPeer>? = null
    }

    open class AwgPeer {
        @JvmField var address: String? = null
        @JvmField var port: Int? = null
        @JvmField var public_key: String? = null
        @JvmField var preshared_key: String? = null
        @JvmField var allowed_ips: List<String>? = null
        @JvmField var persistent_keepalive_interval: String? = null
        @JvmField var reserved: List<Int>? = null
    }

    open class Outbound_MasterDnsVPNOptions : Outbound() {
        @JvmField var config: String? = null
        @JvmField var resolvers: List<String>? = null
        @JvmField var profile_dir: String? = null
    }

    open class Outbound_ByeDPIOptions : Outbound() {
        @JvmField var cli: String? = null
    }

    open class Outbound_HysteriaOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var up: String? = null
        @JvmField var up_mbps: Int? = null
        @JvmField var down: String? = null
        @JvmField var down_mbps: Int? = null
        @JvmField var obfs: String? = null
        @JvmField var auth: String? = null
        @JvmField var auth_str: String? = null
        @JvmField var recv_window_conn: Long? = null
        @JvmField var recv_window: Long? = null
        @JvmField var disable_mtu_discovery: Boolean? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var server_ports: List<String>? = null
        @JvmField var hop_interval: String? = null
    }

    open class Outbound_TorOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var executable_path: String? = null
        @JvmField var extra_args: List<String>? = null
        @JvmField var data_directory: String? = null
        @JvmField var torrc: Map<String, String>? = null
    }

    open class Outbound_SSHOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var user: String? = null
        @JvmField var password: String? = null
        @JvmField var private_key: String? = null
        @JvmField var private_key_path: String? = null
        @JvmField var private_key_passphrase: String? = null
        @JvmField var host_key: List<String>? = null
        @JvmField var host_key_algorithms: List<String>? = null
        @JvmField var client_version: String? = null
        @JvmField var cipher: List<String>? = null
        @JvmField var mac: List<String>? = null
        @JvmField var kex_algorithm: List<String>? = null
    }

    open class Outbound_ShadowTLSOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var version: Int? = null
        @JvmField var password: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
    }

    open class Outbound_ShadowsocksROptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var method: String? = null
        @JvmField var password: String? = null
        @JvmField var obfs: String? = null
        @JvmField var obfs_param: String? = null
        @JvmField var protocol: String? = null
        @JvmField var protocol_param: String? = null
        @JvmField var network: String? = null
    }

    open class Outbound_VLESSOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var uuid: String? = null
        @JvmField var flow: String? = null
        @JvmField var encryption: String? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var multiplex: MultiplexOptions? = null
        @JvmField var transport: V2RayTransportOptions? = null
        @JvmField var packet_encoding: String? = null
    }

    open class Outbound_TUICOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var uuid: String? = null
        @JvmField var password: String? = null
        @JvmField var congestion_control: String? = null
        @JvmField var udp_relay_mode: String? = null
        @JvmField var udp_over_stream: Boolean? = null
        @JvmField var zero_rtt_handshake: Boolean? = null
        @JvmField var heartbeat: Long? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var disable_path_mtu_discovery: Boolean? = null
        @JvmField var idle_timeout: String? = null
        @JvmField var keep_alive_period: String? = null
        @JvmField var initial_packet_size: Int? = null
        @JvmField var max_concurrent_streams: Int? = null
        @JvmField var stream_receive_window: Long? = null
        @JvmField var connection_receive_window: Long? = null
        @JvmField var bind_address_no_port: Boolean? = null
        @JvmField var disable_tcp_keep_alive: Boolean? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var fallback_network_type: List<String>? = null
        @JvmField var netns: String? = null
        @JvmField var network_strategy: String? = null
        @JvmField var network_type: List<String>? = null
        @JvmField var tcp_keep_alive: String? = null
        @JvmField var tcp_keep_alive_interval: String? = null
    }

    open class Outbound_JuicityOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var uuid: String? = null
        @JvmField var password: String? = null
        @JvmField var network: String? = null
        @JvmField var pin_cert_sha256: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var bind_address_no_port: Boolean? = null
        @JvmField var disable_tcp_keep_alive: Boolean? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var fallback_network_type: List<String>? = null
        @JvmField var netns: String? = null
        @JvmField var network_strategy: String? = null
        @JvmField var network_type: List<String>? = null
        @JvmField var tcp_keep_alive: String? = null
        @JvmField var tcp_keep_alive_interval: String? = null
    }

    open class Outbound_Hysteria2Options : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: Long? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var fallback_delay: Long? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var up_mbps: Int? = null
        @JvmField var down_mbps: Int? = null
        @JvmField var obfs: Hysteria2Obfs? = null
        @JvmField var password: String? = null
        @JvmField var network: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var server_ports: List<String>? = null
        @JvmField var hop_interval: String? = null
        @JvmField var bbr_profile: String? = null
        @JvmField var brutal_debug: Boolean? = null
        @JvmField var disable_chrome_parrot: Boolean? = null
        @JvmField var disable_path_mtu_discovery: Boolean? = null
        @JvmField var hop_interval_max: String? = null
        @JvmField var idle_timeout: String? = null
        @JvmField var keep_alive_period: String? = null
        @JvmField var initial_packet_size: Int? = null
        @JvmField var max_concurrent_streams: Int? = null
        @JvmField var stream_receive_window: Long? = null
        @JvmField var connection_receive_window: Long? = null
        @JvmField var bind_address_no_port: Boolean? = null
        @JvmField var disable_tcp_keep_alive: Boolean? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var fallback_network_type: List<String>? = null
        @JvmField var netns: String? = null
        @JvmField var network_strategy: String? = null
        @JvmField var network_type: List<String>? = null
        @JvmField var tcp_keep_alive: String? = null
        @JvmField var tcp_keep_alive_interval: String? = null
        @JvmField var realm: Hysteria2Realm? = null
    }

    open class Outbound_SelectorOptions : Outbound() {
        @JvmField var outbounds: MutableList<String>? = null
        @JsonName("default")
        @JvmField var default_: String? = null
    }

    open class Outbound_URLTestOptions : Outbound() {
        @JvmField var outbounds: MutableList<String>? = null
        @JvmField var url: String? = null
        @JvmField var interval: Long? = null
        @JvmField var tolerance: Int? = null
    }

    open class Rule_DefaultOptions : Rule() {
        @JvmField var inbound: List<String>? = null
        @JvmField var ip_version: Int? = null
        @JvmField var network: List<String>? = null
        @JvmField var auth_user: List<String>? = null
        @JvmField var protocol: List<String>? = null
        @JvmField var domain: MutableList<String>? = null
        @JvmField var domain_suffix: MutableList<String>? = null
        @JvmField var domain_keyword: MutableList<String>? = null
        @JvmField var domain_regex: MutableList<String>? = null
        @JvmField var rule_set: MutableList<String>? = null
        @JvmField var source_ip_is_private: Boolean? = null
        @JvmField var ip_is_private: Boolean? = null
        @JvmField var source_ip_cidr: List<String>? = null
        @JvmField var ip_cidr: MutableList<String>? = null
        @JvmField var source_port: MutableList<Int>? = null
        @JvmField var source_port_range: MutableList<String>? = null
        @JvmField var port: MutableList<Int>? = null
        @JvmField var port_range: MutableList<String>? = null
        @JvmField var process_name: List<String>? = null
        @JvmField var process_path: List<String>? = null
        @JvmField var package_name: List<String>? = null
        @JvmField var user: List<String>? = null
        @JvmField var user_id: List<Int>? = null
        @JvmField var clash_mode: String? = null
        @JvmField var invert: Boolean? = null
        @JvmField var action: String? = null
        @JvmField var outbound: String? = null
    }

    open class DNSRule_DefaultOptions : DNSRule() {
        @JvmField var inbound: List<String>? = null
        @JvmField var ip_version: Int? = null
        @JvmField var query_type: List<String>? = null
        @JvmField var network: List<String>? = null
        @JvmField var auth_user: List<String>? = null
        @JvmField var protocol: List<String>? = null
        @JvmField var domain: MutableList<String>? = null
        @JvmField var domain_suffix: MutableList<String>? = null
        @JvmField var domain_keyword: MutableList<String>? = null
        @JvmField var domain_regex: MutableList<String>? = null
        @JvmField var rule_set: MutableList<String>? = null
        @JvmField var source_ip_cidr: List<String>? = null
        @JvmField var source_port: MutableList<Int>? = null
        @JvmField var source_port_range: MutableList<String>? = null
        @JvmField var port: MutableList<Int>? = null
        @JvmField var port_range: MutableList<String>? = null
        @JvmField var process_name: List<String>? = null
        @JvmField var process_path: List<String>? = null
        @JvmField var package_name: List<String>? = null
        @JvmField var user: List<String>? = null
        @JvmField var user_id: List<Int>? = null
        @JvmField var outbound: List<String>? = null
        @JvmField var clash_mode: String? = null
        @JvmField var invert: Boolean? = null
        @JvmField var server: String? = null
        @JvmField var disable_cache: Boolean? = null
        @JvmField var rewrite_ttl: Int? = null
    }

    open class V2RayTransportOptions_HTTPOptions : V2RayTransportOptions() {
        @JvmField var host: List<String>? = null
        @JvmField var path: String? = null
        @JvmField var method: String? = null
        @JvmField var headers: MutableMap<String, String>? = null
        @JvmField var idle_timeout: Long? = null
        @JvmField var ping_timeout: Long? = null
    }

    open class V2RayTransportOptions_WebsocketOptions : V2RayTransportOptions() {
        @JvmField var path: String? = null
        @JvmField var headers: MutableMap<String, String>? = null
        @JvmField var max_early_data: Int? = null
        @JvmField var early_data_header_name: String? = null
    }

    open class V2RayTransportOptions_GRPCOptions : V2RayTransportOptions() {
        @JvmField var service_name: String? = null
        @JvmField var idle_timeout: Long? = null
        @JvmField var ping_timeout: Long? = null
        @JvmField var permit_without_stream: Boolean? = null
    }

    open class V2RayTransportOptions_HTTPUpgradeOptions : V2RayTransportOptions() {
        @JvmField var host: String? = null
        @JvmField var path: String? = null
    }

    open class V2RayTransportOptions_XHTTPOptions : V2RayTransportOptions() {
        @JvmField var mode: String? = null
        @JvmField var host: String? = null
        @JvmField var path: String? = null
        @JvmField var download: kotlinx.serialization.json.JsonElement? = null
        @JvmField var xmux: kotlinx.serialization.json.JsonElement? = null
        @JvmField var headers: MutableMap<String, String>? = null
        @JvmField var x_padding_bytes: kotlinx.serialization.json.JsonElement? = null
        @JvmField var no_grpc_header: kotlinx.serialization.json.JsonElement? = null
        @JvmField var sc_max_each_post_bytes: kotlinx.serialization.json.JsonElement? = null
        @JvmField var sc_min_posts_interval_ms: kotlinx.serialization.json.JsonElement? = null
        @JvmField var x_padding_obfs_mode: kotlinx.serialization.json.JsonElement? = null
        @JvmField var x_padding_key: kotlinx.serialization.json.JsonElement? = null
        @JvmField var x_padding_header: kotlinx.serialization.json.JsonElement? = null
        @JvmField var x_padding_placement: kotlinx.serialization.json.JsonElement? = null
        @JvmField var x_padding_method: kotlinx.serialization.json.JsonElement? = null
        @JvmField var uplink_http_method: kotlinx.serialization.json.JsonElement? = null
        @JvmField var session_placement: kotlinx.serialization.json.JsonElement? = null
        @JvmField var session_key: kotlinx.serialization.json.JsonElement? = null
        @JvmField var session_id_table: kotlinx.serialization.json.JsonElement? = null
        @JvmField var session_id_length: kotlinx.serialization.json.JsonElement? = null
        @JvmField var congestion_controller: kotlinx.serialization.json.JsonElement? = null
        @JvmField var cwnd: kotlinx.serialization.json.JsonElement? = null
        @JvmField var seq_placement: kotlinx.serialization.json.JsonElement? = null
        @JvmField var seq_key: kotlinx.serialization.json.JsonElement? = null
        @JvmField var uplink_data_placement: kotlinx.serialization.json.JsonElement? = null
        @JvmField var uplink_data_key: kotlinx.serialization.json.JsonElement? = null
        @JvmField var uplink_chunk_size: kotlinx.serialization.json.JsonElement? = null
        @JvmField var no_sse_header: kotlinx.serialization.json.JsonElement? = null
        @JvmField var sc_max_buffered_posts: kotlinx.serialization.json.JsonElement? = null
        @JvmField var sc_stream_up_server_secs: kotlinx.serialization.json.JsonElement? = null
        @JvmField var server_max_header_bytes: kotlinx.serialization.json.JsonElement? = null
    }

    open class V2RayTransportOptions_KCPOptions : V2RayTransportOptions() {
        @JvmField var mtu: Int? = null
        @JvmField var tti: Int? = null
        @JvmField var uplink_capacity: Int? = null
        @JvmField var downlink_capacity: Int? = null
        @JvmField var congestion: Boolean? = null
        @JvmField var read_buffer_size: Int? = null
        @JvmField var write_buffer_size: Int? = null
        @JvmField var cwnd_multiplier: Int? = null
        @JvmField var header_type: String? = null
        @JvmField var seed: String? = null
    }

    open class Outbound_AnyTLSOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: String? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var network_strategy: String? = null
        @JvmField var network_type: List<String>? = null
        @JvmField var fallback_network_type: List<String>? = null
        @JvmField var fallback_delay: String? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var password: String? = null
        @JvmField var idle_session_check_interval: String? = null
        @JvmField var idle_session_timeout: String? = null
        @JvmField var min_idle_session: Int? = null
        @JvmField var client_metadata: Any? = null
        @JvmField var bind_address_no_port: Boolean? = null
        @JvmField var disable_tcp_keep_alive: Boolean? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var netns: String? = null
        @JvmField var tcp_keep_alive: String? = null
        @JvmField var tcp_keep_alive_interval: String? = null
    }

    open class Outbound_SnellOptions : Outbound() {
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var connect_timeout: String? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var network_strategy: String? = null
        @JvmField var network_type: List<String>? = null
        @JvmField var fallback_network_type: List<String>? = null
        @JvmField var fallback_delay: String? = null
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var psk: String? = null
        @JvmField var userkey: String? = null
        @JvmField var version: Int? = null
        @JvmField var network: String? = null
        @JvmField var obfs_mode: String? = null
        @JvmField var obfs_host: String? = null
        @JvmField var mode: String? = null
        @JvmField var quic_proxy_mode: Boolean? = null
        @JvmField var reuse: Boolean? = null
    }

    open class OptimisticDNSOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var timeout: String? = null
    }

    open class DomainResolveOptions : SingBoxOption() {
        @JvmField var server: String? = null
        @JvmField var strategy: String? = null
        @JvmField var disable_cache: Boolean? = null
        @JvmField var rewrite_ttl: Int? = null
        @JvmField var client_subnet: String? = null
    }

    open class Outbound_NaiveOptions : Outbound() {
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var username: String? = null
        @JvmField var password: String? = null
        @JvmField var insecure_concurrency: Int? = null
        @JvmField var extra_headers: Map<String, String>? = null
        @JvmField var udp_over_tcp: Boolean? = null
        @JvmField var quic: Boolean? = null
        @JvmField var quic_congestion_control: String? = null
        @JvmField var stream_receive_window: Long? = null
        @JvmField var quic_session_receive_window: Long? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var bind_address_no_port: Boolean? = null
        @JvmField var connect_timeout: String? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var tcp_keep_alive: String? = null
        @JvmField var tcp_keep_alive_interval: String? = null
        @JvmField var disable_tcp_keep_alive: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var network_strategy: String? = null
        @JvmField var network_type: List<String>? = null
        @JvmField var fallback_network_type: List<String>? = null
        @JvmField var fallback_delay: String? = null
    }

    open class Outbound_TrustTunnelOptions : Outbound() {
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var network: Any? = null
        @JvmField var username: String? = null
        @JvmField var password: String? = null
        @JvmField var health_check: Boolean? = null
        @JvmField var quic: Boolean? = null
        @JvmField var quic_congestion_control: String? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var detour: String? = null
        @JvmField var bind_interface: String? = null
        @JvmField var inet4_bind_address: String? = null
        @JvmField var inet6_bind_address: String? = null
        @JvmField var protect_path: String? = null
        @JvmField var routing_mark: Int? = null
        @JvmField var reuse_addr: Boolean? = null
        @JvmField var bind_address_no_port: Boolean? = null
        @JvmField var connect_timeout: String? = null
        @JvmField var tcp_fast_open: Boolean? = null
        @JvmField var tcp_multi_path: Boolean? = null
        @JvmField var tcp_keep_alive: String? = null
        @JvmField var tcp_keep_alive_interval: String? = null
        @JvmField var disable_tcp_keep_alive: Boolean? = null
        @JvmField var udp_fragment: Boolean? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var domain_strategy: String? = null
        @JvmField var network_strategy: String? = null
        @JvmField var network_type: List<String>? = null
        @JvmField var fallback_network_type: List<String>? = null
        @JvmField var fallback_delay: String? = null
    }

    open class TailcatDERPServer : SingBoxOption() {
        @JvmField var host_name: String? = null
        @JvmField var ipv4: String? = null
        @JvmField var ipv6: String? = null
        @JvmField var stun_port: Int? = null
        @JvmField var stun_only: Boolean? = null
        @JvmField var derp_port: Int? = null
        @JvmField var insecure_for_tests: Boolean? = null
    }

    open class Outbound_TailcatOptions : Outbound() {
        @JvmField var server_public_key: String? = null
        @JvmField var server_disco_key: String? = null
        @JvmField var private_key: String? = null
        @JvmField var derp_map_url: String? = null
        @JvmField var derp_region: Int? = null
        @JvmField var derp_servers: List<TailcatDERPServer>? = null
        @JvmField var detour: String? = null
        @JvmField var domain_resolver: Any? = null
    }

    open class Endpoint : SingBoxOption() {
        @JvmField var type: String? = null
        @JvmField var tag: String? = null
    }

    open class TailscaleSSHServerOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
    }

    open class Endpoint_TailscaleOptions : Endpoint() {
        @JvmField var state_directory: String? = null
        @JvmField var auth_key: String? = null
        @JvmField var control_url: String? = null
        @JvmField var ephemeral: Boolean? = null
        @JvmField var hostname: String? = null
        @JvmField var accept_routes: Boolean? = null
        @JvmField var exit_node: String? = null
        @JvmField var exit_node_allow_lan_access: Boolean? = null
        @JvmField var advertise_routes: List<String>? = null
        @JvmField var advertise_exit_node: Boolean? = null
        @JvmField var advertise_tags: List<String>? = null
        @JvmField var listen_port: Int? = null
        @JvmField var taildrop_directory: String? = null
        @JvmField var ssh_server: TailscaleSSHServerOptions? = null
        @JvmField var system_interface: Boolean? = null
        @JvmField var system_interface_name: String? = null
        @JvmField var system_interface_mtu: Int? = null
        @JvmField var udp_timeout: String? = null
        @JvmField var detour: String? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var relay_server_port: Int? = null
        @JvmField var relay_server_static_endpoints: List<String>? = null
        @JvmField var on_demand: Boolean? = null
    }

    open class Endpoint_MASQUEClientOptions : Endpoint() {
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var local_address: List<String>? = null
        @JvmField var path: String? = null
        @JvmField var http_version: Int? = null
        @JvmField var disable_version_fallback: Boolean? = null
        @JvmField var headers: Map<String, List<String>>? = null
        @JvmField var mtu: Int? = null
        @JvmField var tls: OutboundTLSOptions? = null
        @JvmField var detour: String? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var udp_mapping: String? = null
        @JvmField var udp_filtering: String? = null
        @JvmField var udp_nat_max: Int? = null
        @JvmField var on_demand: Boolean? = null
    }

    open class OpenVPNControlWrapOptions : SingBoxOption() {
        @JvmField var type: String? = null
        @JvmField var key: String? = null
        @JvmField var direction: Int? = null
    }

    open class OpenVPNOutboundTLSOptions : SingBoxOption() {
        @JvmField var enabled: Boolean? = null
        @JvmField var server_name: String? = null
        @JvmField var server_name_type: String? = null
        @JvmField var remote_certificate_ku: List<String>? = null
        @JvmField var remote_certificate_eku: List<String>? = null
        @JvmField var certificate: String? = null
        @JvmField var client_certificate: String? = null
        @JvmField var client_key: String? = null
        @JvmField var peer_fingerprint: String? = null
        @JvmField var control_wrap: OpenVPNControlWrapOptions? = null
    }

    open class Endpoint_OpenVPNClientOptions : Endpoint() {
        @JvmField var server: String? = null
        @JvmField var server_port: Int? = null
        @JvmField var network: String? = null
        @JvmField var username: String? = null
        @JvmField var password: String? = null
        @JvmField var cipher: String? = null
        @JvmField var data_ciphers: List<String>? = null
        @JvmField var auth: String? = null
        @JvmField var compression: String? = null
        @JvmField var redirect_gateway: Boolean? = null
        @JvmField var tls: OpenVPNOutboundTLSOptions? = null
        @JvmField var detour: String? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var udp_mapping: String? = null
        @JvmField var udp_filtering: String? = null
        @JvmField var udp_nat_max: Int? = null
        @JvmField var on_demand: Boolean? = null
    }

    open class OpenConnectTLSOptions : SingBoxOption() {
        @JvmField var peer_fingerprint: String? = null
        @JvmField var certificate_authority: String? = null
        @JvmField var client_certificate: String? = null
        @JvmField var client_key: String? = null
        @JvmField var client_key_password: String? = null
        @JvmField var mca_certificate: String? = null
        @JvmField var mca_key: String? = null
        @JvmField var mca_key_password: String? = null
    }

    open class Endpoint_OpenConnectOptions : Endpoint() {
        @JvmField var server: String? = null
        @JvmField var flavor: String? = null
        @JvmField var username: String? = null
        @JvmField var password: String? = null
        @JvmField var auth_group: String? = null
        @JvmField var reported_os: String? = null
        @JvmField var user_agent: String? = null
        @JvmField var local_hostname: String? = null
        @JvmField var allow_insecure_crypto: Boolean? = null
        @JvmField var tls: OpenConnectTLSOptions? = null
        @JvmField var detour: String? = null
        @JvmField var domain_resolver: Any? = null
        @JvmField var cookie: String? = null
        @JvmField var token: OpenConnectTokenOptions? = null
        @JvmField var version: String? = null
        @JvmField var mobile: OpenConnectMobileOptions? = null
        @JvmField var csd: OpenConnectCSDOptions? = null
        @JvmField var hip: OpenConnectHIPOptions? = null
        @JvmField var tncc: OpenConnectTNCCOptions? = null
        @JvmField var fortinet_host_check: OpenConnectFortinetHostCheckOptions? = null
        @JvmField var no_udp: Boolean? = null
        @JvmField var dtls_local_port: Int? = null
        @JvmField var compression_disabled: Boolean? = null
        @JvmField var compression_mode: String? = null
        @JvmField var ipv6_disabled: Boolean? = null
        @JvmField var http_keepalive_disabled: Boolean? = null
        @JvmField var xml_post_disabled: Boolean? = null
        @JvmField var external_auth_disabled: Boolean? = null
        @JvmField var password_authentication_disabled: Boolean? = null
        @JvmField var tcp_keep_alive_enabled: Boolean? = null
        @JvmField var pfs: Boolean? = null
        @JvmField var mtu: Int? = null
        @JvmField var base_mtu: Int? = null
        @JvmField var dpd_interval: String? = null
        @JvmField var reconnect_timeout: String? = null
        @JvmField var trojan_interval: String? = null
        @JvmField var queue_length: Int? = null
        @JvmField var form_entries: List<OpenConnectFormEntryOptions>? = null
        @JvmField var udp_timeout: String? = null
        @JvmField var udp_mapping: String? = null
        @JvmField var udp_filtering: String? = null
        @JvmField var udp_nat_max: Int? = null
        @JvmField var on_demand: Boolean? = null
    }

}
