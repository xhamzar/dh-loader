// DH Horizon standalone native .so — TANPA API loader mana pun.
// Begitu .so ini dimuat ke proses Minecraft oleh pemuat apa pun,
// constructor-nya langsung jalan: probe anchor render-distance temuan
// hamzar di libminecraftpe.so 1.26.71.1, hasil ke logcat tag DHHorizon.
// Belum patch memori: anchor harus terbukti COCOK di HP asli dulu.
#include <android/log.h>
#include <cstdio>
#include <cstring>
#include <string>
#include <vector>
#include <pthread.h>
#include <unistd.h>

namespace {
constexpr const char* kTag = "DHHorizon";
struct Range { uintptr_t start; uintptr_t end; bool readable; };

std::vector<Range> libRanges() {
  std::vector<Range> out;
  FILE* f = std::fopen("/proc/self/maps", "r");
  if (!f) return out;
  char line[1024];
  while (std::fgets(line, sizeof(line), f)) {
    if (!std::strstr(line, "libminecraftpe.so")) continue;
    unsigned long long s = 0, e = 0; char perms[8] = {};
    if (std::sscanf(line, "%llx-%llx %7s", &s, &e, perms) == 3)
      out.push_back({(uintptr_t)s, (uintptr_t)e, perms[0] == 'r'});
  }
  std::fclose(f);
  return out;
}

bool readableAt(const std::vector<Range>& rs, uintptr_t a, size_t n) {
  for (auto& r : rs) if (r.readable && a >= r.start && a + n <= r.end) return true;
  return false;
}

void probe() {
  auto ranges = libRanges();
  std::string report = "DH Horizon standalone probe\n";
  char buf[256];
  if (ranges.empty()) {
    report += "libminecraftpe.so belum termuat\n";
    __android_log_print(ANDROID_LOG_WARN, kTag, "%s", report.c_str());
    return;
  }
  uintptr_t base = ranges.front().start;
  for (auto& r : ranges) base = base < r.start ? base : r.start;
  std::snprintf(buf, sizeof(buf), "libminecraftpe.so base=0x%lx ranges=%zu\n",
                (unsigned long)base, ranges.size());
  report += buf;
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
  std::snprintf(buf, sizeof(buf), "parser kandidat 0xa1c9f08 readable=%d\n",
                readableAt(ranges, base + 0xa1c9f08, 16) ? 1 : 0);
  report += buf;
  __android_log_print(ANDROID_LOG_INFO, kTag, "%s", report.c_str());
  for (const char* path : {"/sdcard/DHHorizon-probe.txt", "dhhorizon-probe.txt"}) {
    if (FILE* o = std::fopen(path, "w")) { std::fputs(report.c_str(), o); std::fclose(o); break; }
  }
}

void* worker(void*) {
  // Tunggu lib game termuat (maks ~30 detik), lalu probe sekali.
  for (int i = 0; i < 60; ++i) {
    if (!libRanges().empty()) break;
    usleep(500 * 1000);
  }
  probe();
  return nullptr;
}
}  // namespace

extern "C" __attribute__((visibility("default"))) void dhhorizon_probe_now() { probe(); }

__attribute__((constructor)) static void dhhorizon_init() {
  __android_log_print(ANDROID_LOG_INFO, kTag, "DH Horizon standalone .so termuat, probe dimulai");
  pthread_t t;
  if (pthread_create(&t, nullptr, worker, nullptr) == 0) pthread_detach(t);
}
