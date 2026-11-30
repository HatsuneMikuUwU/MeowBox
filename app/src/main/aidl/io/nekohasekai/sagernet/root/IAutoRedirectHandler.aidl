package io.nekohasekai.sagernet.root;

import android.os.ParcelFileDescriptor;

interface IAutoRedirectHandler {
    oneway void writeLog(int level, String message);
    int judgeFlow(int ipProtocol, String sourceAddress, int sourcePort, String destinationAddress, int destinationPort, in byte[] firstPacket);
    ParcelFileDescriptor getRedirectListener();
    ParcelFileDescriptor getRouteAddressSet();
}
