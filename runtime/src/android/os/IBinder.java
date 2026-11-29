package android.os;

public interface IBinder {
    void attachInterface(android.os.IInterface owner, String descriptor);
    String getInterfaceDescriptor();
    boolean pingBinder();
    boolean isBinderAlive();
    android.os.IInterface queryLocalInterface(String descriptor);
    boolean transact(int code, Parcel data, Parcel reply, int flags) throws RemoteException;

    interface DeathRecipient {
        void binderDied();
    }

    class RemoteException extends android.util.AndroidException {
        public RemoteException() {}
        public RemoteException(String message) { super(message); }
    }
}
