import android.content.Context;
import android.content.ContextWrapper;
import java.util.Locale;

/**
 * Prints the odometers, external charging meter, fuel counter and HV battery health index of a
 * BYD Sealion 6 head unit. Calls only getters. Runs as the adb shell user through
 * app_process; see ../../read-sl6.
 *
 * Exit status: 0 all values read, 1 the probe failed, 2 some value was unavailable.
 */
public class Sl6Read {
  /** Statistic device type, and features on it that have no named getter in use here. */
  static final int DEV_STATISTIC = 1014;
  static final int STATISTIC_TOTAL_MILEAGE = 0x4A502010; // 0.1 km
  static final int STATISTIC_BATTERY_HEALTHY_INDEX = 0x44400028;

  /** Answers the client-side BYDAUTO_* permission checks so getInstance() works as shell. */
  static class PermCtx extends ContextWrapper {
    PermCtx(Context b) { super(b); }
    public void enforceCallingOrSelfPermission(String p, String m) {}
    public int checkCallingOrSelfPermission(String p) { return 0; }
    public void enforceCallingPermission(String p, String m) {}
    public int checkCallingPermission(String p) { return 0; }
    public void enforcePermission(String p, int pid, int uid, String m) {}
    public int checkPermission(String p, int pid, int uid) { return 0; }
  }

  static int rc = 0;

  static Object dev(String cls, Context c) throws Exception {
    return Class.forName(cls).getMethod("getInstance", Context.class).invoke(null, c);
  }

  static double get(Object dev, String name) throws Exception {
    return ((Number) dev.getClass().getMethod(name).invoke(dev)).doubleValue();
  }

  static int feature(Object mgr, int id) throws Exception {
    return (Integer) mgr.getClass().getMethod("getInt", int.class, int.class)
        .invoke(mgr, DEV_STATISTIC, id);
  }

  /** Prints name=value, or reports it unavailable when outside [0, max] (sentinels are negative). */
  static void put(String name, double v, double max, String fmt) {
    if (v >= 0 && v <= max) {
      System.out.println(name + "=" + String.format(Locale.ROOT, fmt, v));
    } else {
      System.err.println("ERROR: " + name + " unavailable (raw " + v + "); is the car on?");
      rc = 2;
    }
  }

  public static void main(String[] a) {
    try {
      Class.forName("android.os.Looper").getMethod("prepareMainLooper").invoke(null);
      Class<?> at = Class.forName("android.app.ActivityThread");
      Object t = at.getMethod("systemMain").invoke(null);
      Context pc = new PermCtx((Context) at.getMethod("getSystemContext").invoke(t));
      Object stat = dev("android.hardware.bydauto.statistic.BYDAutoStatisticDevice", pc);
      Object inst = dev("android.hardware.bydauto.instrument.BYDAutoInstrumentDevice", pc);
      Object mgr = pc.getClass().getMethod("getSystemService", String.class).invoke(pc, "auto");

      double hev = get(stat, "getHEVMileageValue");
      double ev = get(stat, "getEVMileageValue");
      double total = feature(mgr, STATISTIC_TOTAL_MILEAGE) / 10.0;
      double plug = get(inst, "getExternalChargingPower");
      double fuel = get(stat, "getTotalFuelConValue");
      double soh = feature(mgr, STATISTIC_BATTERY_HEALTHY_INDEX);

      put("hev_odo_km", hev, 1e7, "%.0f");
      put("ev_odo_km", ev, 1e7, "%.0f");
      put("total_odo_km", total, 1e7, "%.1f");
      put("plug_meter_kwh", plug, 1e7, "%.1f");
      put("fuel_used_l", fuel, 1e7, "%.1f");
      put("hv_soh_index", soh, 100, "%.0f");
      if (rc == 0 && Math.abs(hev + ev - Math.floor(total)) > 1) {
        System.err.println("WARNING: hev + ev (" + (hev + ev) + ") != total (" + total + ")");
      }
    } catch (Throwable e) {
      System.err.println("ERROR: " + (e.getCause() != null ? e.getCause() : e));
      rc = 1;
    }
    System.out.flush();
    System.exit(rc);
  }
}
