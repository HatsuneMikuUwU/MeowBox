<div align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="112" height="112" alt="MeowBox Icon" />
  <h1>MeowBox</h1>
  <p><strong>A modern Material 3 Expressive proxy client for Android powered by sing-box.</strong></p>

  <p>
    <a href="https://github.com/HatsuneMikuUwU/MeowBox/releases">
      <img src="https://img.shields.io/github/v/release/HatsuneMikuUwU/MeowBox?style=for-the-badge&logo=github&color=6750A4" alt="Release" />
    </a>
    <a href="https://github.com/HatsuneMikuUwU/MeowBox/releases">
      <img src="https://img.shields.io/github/downloads/HatsuneMikuUwU/MeowBox/total?style=for-the-badge&logo=github&color=415F91" alt="Downloads" />
    </a>
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 7.0+" />
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/License-GPL--3.0-orange?style=for-the-badge" alt="GPL-3.0" />
    </a>
  </p>

  <p>
    <a href="https://github.com/HatsuneMikuUwU/MeowBox/releases">Downloads</a>
    ·
    <a href="https://t.me/uwuowoumuchannel">Telegram Channel</a>
    ·
    <a href="https://t.me/+MEVNxO_1OjM0Mjll">Telegram Group</a>
    ·
    <a href="https://github.com/HatsuneMikuUwU/MeowBox/issues">Issues</a>
  </p>
</div>

---

## Features

- **Material 3 Expressive UI**: Jetpack Compose interface with dynamic theming, custom colors, AMOLED dark mode, animated backgrounds, and blur effects.
- **Unified sing-box Core**: Native support for modern proxy protocols, built-in **AmneziaWG (1.0–3.1)**, **MasterDnsVPN**, **ByeDPI**, NaiveProxy & TrustTunnel, advanced DNS/TUN/TLS controls, automatic config migration, and optional **Root Mode** (transparent `hev-socks5-tunnel` + iptables routing with LAN/hotspot sharing).
- **Plugin Manager**: Supports external plugins from husi, Exclave, SagerNet, and Matsuri, plus **ShadowQUIC / SunnyQUIC** and **Custom Plugin** profiles.
- **Subscriptions & Dashboard**: Supports common subscription formats (including `amneziawg://`, `awg://`, `wg://`, `vpn://`, `stormdns://`, `.conf`, and Clash YAML), Device ID customization, drag-and-drop sorting, and the built-in **MetaCubeXD** dashboard.

## Supported Protocols

- **Core**: Direct, SOCKS, HTTP(S), SSH, WireGuard, AmneziaWG (1.0–3.1), MasterDnsVPN, ByeDPI, Tailscale, Tailcat, MASQUE, OpenVPN, OpenConnect, TrustTunnel
- **Proxy**: VLESS, VMess, Trojan, Shadowsocks, ShadowsocksR, AnyTLS, ShadowTLS
- **QUIC**: Hysteria 1 / 2, TUIC, Juicity, Snell
- **Plugins**: NaïveProxy (built-in or plugin), Mieru, ShadowQUIC / SunnyQUIC, Trojan-Go, Custom Plugin

## Downloads

Get the latest builds from **[GitHub Releases](https://github.com/HatsuneMikuUwU/MeowBox/releases)**.

> [!WARNING]
> MeowBox is distributed exclusively through GitHub Releases and the official Telegram channels. Do not install unofficial reuploads.

## Building from Source

```bash
git clone --recursive https://github.com/HatsuneMikuUwU/MeowBox.git
cd MeowBox

# Check local toolchain & environment
./run doctor

# Build native libcore, download geo assets, and assemble APK
./run core
./run assets
./run apk release   # or: ./run apk debug
```

Run `./run help` (or `make help`) to see all development commands (`core sync`, `core test`, `hevtun`, `all`, `clean`). All core and NDK versions are centrally managed in `buildScript/versions.env`.

## Disclaimer

> This project is intended for technical research and learning purposes only and does not provide any proxy service. Users are solely responsible for complying with local laws and regulations.

## Credits & License

- **Core**: [SagerNet/sing-box](https://github.com/SagerNet/sing-box), AmneziaWG (`amneziawg-go`), MasterDnsVPN, ByeDPI
- **Upstream**: [MatsuriDayo/NekoBoxForAndroid](https://github.com/MatsuriDayo/NekoBoxForAndroid), [SagerNet/SagerNet](https://github.com/SagerNet/SagerNet), [shadowsocks/shadowsocks-android](https://github.com/shadowsocks/shadowsocks-android)
- **Dashboard**: [MetaCubeX/metacubexd](https://github.com/MetaCubeX/metacubexd)
- **Inspiration**: [AnimeX](https://github.com/HatsuneMikuUwU/AnimeX-App), [husi](https://github.com/xchacha20-poly1305/husi), [NekoBoxPlus](https://github.com/eleutherifer/NekoBoxPlus)

Licensed under **GPL-3.0** — see [LICENSE](LICENSE).
