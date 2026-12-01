# MeowBox Development Guide

Panduan singkat untuk develop & build MeowBox secara lokal.

## Prasyarat

- **Go** ≥ 1.27 (direkomendasikan 1.27.4)
- **Android SDK** + **NDK 30.0.16248370**
- **JDK 17**
- `git`, `python3`, `curl`, `xz`

```bash
# Contoh instalasi NDK via sdkmanager
sdkmanager --install "ndk;30.0.16248370"
```

## Struktur Build System

```
buildScript/
├── init/
│   ├── env.sh                 # SRC_ROOT + compiler flags per ABI
│   ├── env_ndk.sh             # Deteksi ANDROID_NDK_HOME
│   └── action/
│       └── prepare_gradle.sh  # Download geo assets sebelum Gradle
├── lib/
│   ├── build_libcore.sh       # Wrapper: prepare + build_aar
│   ├── core.sh                # Compatibility shim → build_libcore.sh
│   ├── download_geo_assets.sh # Download geoip/geosite
│   └── core/
│       ├── config.sh          # ★ Versi core, tags, NDK (satu sumber kebenaran)
│       ├── fetch_and_patch.sh # Clone sing-box + apply patches
│       ├── prepare.sh         # Fetch sources + libcore/setup.sh
│       ├── build_aar.sh       # Panggil libcore/bind.sh → app/libs/
│       └── patches/
├── build_hevtun.sh            # Build hev-socks5-tunnel JNI
└── fdroid/prebuild.sh

libcore/                       # Go module (gomobile)
├── setup.sh                   # Install gomobile + go mod tidy
└── bind.sh                    # gomobile bind → libcore.aar

Makefile                       # Entry point utama (make core / assets / apk)
run                            # Dispatcher (./run lib build_libcore)
```

## Workflow Harian

```bash
# Clone (sekali)
git clone --recursive https://github.com/HatsuneMikuUwU/MeowBox.git
cd MeowBox

# Cek environment
make check-env
make status

# Build native core (paling lama, hasilnya di-cache)
make core

# Download geo databases
make assets

# (Opsional) Build hev-socks5-tunnel
make hevtun

# Build APK debug
make apk
# atau
./gradlew app:assembleOssDebug
```

### Perintah Makefile

| Target         | Keterangan                                      |
|----------------|-------------------------------------------------|
| `make core`    | Fetch + patch + build `libcore.aar`             |
| `make assets`  | Download geoip.db + geosite.db                  |
| `make hevtun`  | Build libhev-socks5-tunnel.so + libroottun.so   |
| `make apk`     | Full debug APK                                  |
| `make apk-release` | Release APK (butuh signing)                  |
| `make clean`   | Hapus artifact build                            |
| `make status`  | Tampilkan CORE_VERSION, tags, dll               |

### Alternatif via `./run`

```bash
./run lib build_libcore          # sama dengan make core
./run init action gradle
```

## Mengubah Versi Core / Tags

Edit **satu file saja**:

```
buildScript/lib/core/config.sh
```

Variabel penting:
- `CORE_VERSION` – tag sing-box
- `CORE_BUILD_TAGS` – build tags yang dikirim ke gomobile
- `GOMOBILE_VERSION`
- `ANDROID_NDK_VERSION`

Setelah mengubah, jalankan ulang `make core`.

## Cache di CI

GitHub Actions menghitung hash dari:
- `buildScript/lib/core/**`
- `libcore/*.sh`
- isi `libcore/` (via `git ls-files`)

Kalau cache hit, langkah `gomobile bind` di-skip.  
Kalau kamu mengubah patch atau `config.sh`, cache otomatis invalid.

## Troubleshooting

**NDK not found**
```bash
export ANDROID_HOME=~/Android/Sdk
sdkmanager --install "ndk;30.0.16248370"
make check-env
```

**gomobile / gobind tidak ketemu**
```bash
make core-init   # akan menginstall ulang tooling
```

**Patch gagal (sing-box upstream berubah)**
- Lihat `buildScript/lib/core/patches/`
- Update patch dengan `git diff` dari checkout baru, lalu commit

**libcore.aar tidak ter-update di Android Studio**
- Pastikan file ada di `app/libs/libcore.aar`
- Sync project / Invalidate Caches

## Kontribusi

1. Branch dari `main`
2. Ubah kode / patch
3. `make core && make apk` untuk verifikasi lokal
4. Push → CI akan build ulang libcore + APK
