package android.content;
public abstract class Context {
  public abstract void enforceCallingOrSelfPermission(String p, String m);
  public abstract int checkCallingOrSelfPermission(String p);
  public abstract void enforceCallingPermission(String p, String m);
  public abstract int checkCallingPermission(String p);
  public abstract void enforcePermission(String p, int pid, int uid, String m);
  public abstract int checkPermission(String p, int pid, int uid);
}
