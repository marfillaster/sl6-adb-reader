package android.content;
public class ContextWrapper extends Context {
  public ContextWrapper(Context base) {}
  public void enforceCallingOrSelfPermission(String p, String m) {}
  public int checkCallingOrSelfPermission(String p) { return 0; }
  public void enforceCallingPermission(String p, String m) {}
  public int checkCallingPermission(String p) { return 0; }
  public void enforcePermission(String p, int pid, int uid, String m) {}
  public int checkPermission(String p, int pid, int uid) { return 0; }
}
