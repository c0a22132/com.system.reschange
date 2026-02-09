/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: C:\Users\nakan\AppData\Local\Android\Sdk\build-tools\35.0.0\aidl.exe -pC:\Users\nakan\AppData\Local\Android\Sdk\platforms\android-35\framework.aidl -oD:\Projects\ImesProjects\com.system.reschange\app\build\generated\aidl_source_output_dir\release\out -ID:\Projects\ImesProjects\com.system.reschange\app\src\main\aidl -ID:\Projects\ImesProjects\com.system.reschange\app\src\release\aidl -IC:\Users\nakan\.gradle\caches\8.11.1\transforms\471e809463c7af0d0b893c1e3f18eac0\transformed\core-1.13.1\aidl -IC:\Users\nakan\.gradle\caches\8.11.1\transforms\e5e7a6b6e3950bd1a43c4f6577b0cdb4\transformed\versionedparcelable-1.1.1\aidl -dC:\Users\nakan\AppData\Local\Temp\aidl15797316583991834236.d D:\Projects\ImesProjects\com.system.reschange\app\src\main\aidl\com\system\reschange\IShellService.aidl
 */
package com.system.reschange;
public interface IShellService extends android.os.IInterface
{
  /** Default implementation for IShellService. */
  public static class Default implements com.system.reschange.IShellService
  {
    // Execute a shell command and return the result
    @Override public int exec(java.lang.String command) throws android.os.RemoteException
    {
      return 0;
    }
    // Destroy the service
    @Override public void destroy() throws android.os.RemoteException
    {
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements com.system.reschange.IShellService
  {
    /** Construct the stub at attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an com.system.reschange.IShellService interface,
     * generating a proxy if needed.
     */
    public static com.system.reschange.IShellService asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof com.system.reschange.IShellService))) {
        return ((com.system.reschange.IShellService)iin);
      }
      return new com.system.reschange.IShellService.Stub.Proxy(obj);
    }
    @Override public android.os.IBinder asBinder()
    {
      return this;
    }
    @Override public boolean onTransact(int code, android.os.Parcel data, android.os.Parcel reply, int flags) throws android.os.RemoteException
    {
      java.lang.String descriptor = DESCRIPTOR;
      if (code >= android.os.IBinder.FIRST_CALL_TRANSACTION && code <= android.os.IBinder.LAST_CALL_TRANSACTION) {
        data.enforceInterface(descriptor);
      }
      if (code == INTERFACE_TRANSACTION) {
        reply.writeString(descriptor);
        return true;
      }
      switch (code)
      {
        case TRANSACTION_exec:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          int _result = this.exec(_arg0);
          reply.writeNoException();
          reply.writeInt(_result);
          break;
        }
        case TRANSACTION_destroy:
        {
          this.destroy();
          reply.writeNoException();
          break;
        }
        default:
        {
          return super.onTransact(code, data, reply, flags);
        }
      }
      return true;
    }
    private static class Proxy implements com.system.reschange.IShellService
    {
      private android.os.IBinder mRemote;
      Proxy(android.os.IBinder remote)
      {
        mRemote = remote;
      }
      @Override public android.os.IBinder asBinder()
      {
        return mRemote;
      }
      public java.lang.String getInterfaceDescriptor()
      {
        return DESCRIPTOR;
      }
      // Execute a shell command and return the result
      @Override public int exec(java.lang.String command) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        int _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(command);
          boolean _status = mRemote.transact(Stub.TRANSACTION_exec, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readInt();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      // Destroy the service
      @Override public void destroy() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_destroy, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
    }
    static final int TRANSACTION_exec = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_destroy = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "com.system.reschange.IShellService";
  // Execute a shell command and return the result
  public int exec(java.lang.String command) throws android.os.RemoteException;
  // Destroy the service
  public void destroy() throws android.os.RemoteException;
}
