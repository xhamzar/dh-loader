// DH Horizon native mod (LeviLauncher / Preloader, arm64-v8a)
// Tahap probe: verifikasi anchor render-distance temuan hamzar di proses game
// yang sedang jalan (1.26.71.1), tanpa patch memori dulu supaya tidak crash
// buta. Hasil ditulis ke logcat (tag DHHorizon) dan data/probe.txt.
// Dikombinasikan dengan resource pack DH-RenderDistance48.mcpack yang
// menimpa render_distance_configuration.android.json (levels sampai 48).
#include <android/log.h>
#include <cstdio>
#include <cstring>
#include <filesystem>
#include <fstream>
#include <string>
#include <vector>

#include <pl/Mod.hpp>

namespace {
constexpr const char* kTag = "DHHorizon";

struct Range { uintptr_t start; uintptr_t end; bool readable; std::string path; };

std::vector<Range> libRanges() {
  std::vector<Range> out;
  std::ifstream maps("/proc/self/maps");
  std::string line;
  while (std::getline(maps, line)) {
    if (line.find("libminecraftpe.so") == std::string::npos) continue;
    unsigned long long s = 0, e = 0;
    char perms[8] = {};
    if (std::sscanf(line.c_str(), "%llx-%llx %7s", &s, &e, perms) == 3) {
      out.push_back({(uintptr_t)s, (uintptr_t)e, perms[0] == 'r', line});
    }
  }
  return out;
}

bool readableAt(const std::vector<Range>& ranges, uintptr_t addr, size_t len) {
  for (auto& r : ranges)
    if (r.readable && addr >= r.start && addr + len <= r.end) return true;
  return false;
}

class DhHorizonMod {
 public:
  static DhHorizonMod& instance() { static DhHorizonMod m; return m; }
  DhHorizonMod() : mSelf(*ll::mod::NativeMod::current()) {}

  bool load() {
    __android_log_print(ANDROID_LOG_INFO, kTag, "DH Horizon native loaded v%s", mSelf.getVersion().c_str());
    return true;
  }

  bool enable() {
    auto ranges = libRanges();
    std::string report = "DH Horizon probe\n";
    if (ranges.empty()) {
      report += "libminecraftpe.so belum termuat saat enable()\n";
      __android_log_print(ANDROID_LOG_WARN, kTag, "%s", report.c_str());
      writeReport(report);
      return true;
    }
    uintptr_t base = ranges.front().start;
    for (auto& r : ranges) base = std::min(base, r.start);
    char buf[256];
    std::snprintf(buf, sizeof(buf), "libminecraftpe.so base=0x%lx ranges=%zu\n",
                  (unsigned long)base, ranges.size());
    report += buf;

    // Anchor dari triage hamzar pada 1.26.71.1 (offset file = offset virtual).
    struct Anchor { const char* name; uintptr_t off; };
    const Anchor anchors[] = {
        {"render_distance_levels", 0x1f6f279},
        {"render_distance_type", 0x1f925c8},
        {"render_distance_config", 0x2266c03},
        {"renderDistance", 0x221d69d},
    };
    for (auto& a : anchors) {
      uintptr_t addr = base + a.off;
      size_t len = std::strlen(a.name);
      bool ok = readableAt(ranges, addr, len) &&
                std::memcmp(reinterpret_cast<const void*>(addr), a.name, len) == 0;
      std::snprintf(buf, sizeof(buf), "anchor %s @+0x%lx : %s\n", a.name,
                    (unsigned long)a.off, ok ? "COCOK" : "tidak cocok");
      report += buf;
    }
    // Fungsi parser config kandidat (hamzar): hanya dicatat, belum di-hook.
    std::snprintf(buf, sizeof(buf), "parser kandidat 0xa1c9f08 readable=%d\n",
                  readableAt(ranges, base + 0xa1c9f08, 16) ? 1 : 0);
    report += buf;
    report += "patch memori: belum (menunggu anchor cocok di HP asli)\n";
    __android_log_print(ANDROID_LOG_INFO, kTag, "%s", report.c_str());
    writeReport(report);
    return true;
  }

  bool disable() { return true; }

 private:
  ll::mod::NativeMod& mSelf;
  void writeReport(const std::string& report) {
    std::error_code ec;
    std::filesystem::create_directories(mSelf.getDataDir(), ec);
    std::ofstream out(mSelf.getDataDir() / "probe.txt", std::ios::trunc);
    if (out) out << report;
  }
};
}  // namespace

PL_REGISTER_MOD(DhHorizonMod, DhHorizonMod::instance())
