package com.binance.sbe.sbesampleapp;

import org.agrona.concurrent.UnsafeBuffer;
import spot_stream.*;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.PrintStream;

public class Stream {
    public static void process() throws Exception {
        DataInputStream in = new DataInputStream(
                new BufferedInputStream(System.in, 1 << 16));
        PrintStream out = System.out;

        MessageHeaderDecoder header = new MessageHeaderDecoder();
        TradesStreamEventDecoder tradesStreamEventDecoder = new TradesStreamEventDecoder();
        BestBidAskStreamEventDecoder bestBidAskStreamEventDecoder = new BestBidAskStreamEventDecoder();
        DepthSnapshotStreamEventDecoder depthSnapshotStreamEventDecoder = new DepthSnapshotStreamEventDecoder();
        DepthDiffStreamEventDecoder depthDiffStreamEventDecoder = new DepthDiffStreamEventDecoder();

        while (true) {
            int len;
            try { len = Integer.reverseBytes(in.readInt()); }
            catch (EOFException e) { break; }

            byte[] msg = new byte[len];
            in.readFully(msg);

            UnsafeBuffer buf = new UnsafeBuffer(msg, 0, msg.length);
            header.wrap(buf, 0);

            if (header.templateId() == TradesStreamEventDecoder.TEMPLATE_ID) {
                tradesStreamEventDecoder.wrap(buf, header.encodedLength(),
                        header.blockLength(), header.version());

                out.println(tradesStreamEventDecoder);
            }
            if (header.templateId() == BestBidAskStreamEventDecoder.TEMPLATE_ID) {
                bestBidAskStreamEventDecoder.wrap(buf, header.encodedLength(),
                        header.blockLength(), header.version());

                out.println(bestBidAskStreamEventDecoder);
            }
            if (header.templateId() == DepthSnapshotStreamEventDecoder.TEMPLATE_ID) {
                depthSnapshotStreamEventDecoder.wrap(buf, header.encodedLength(),
                        header.blockLength(), header.version());

                out.println(depthSnapshotStreamEventDecoder);
            }
            if (header.templateId() == DepthDiffStreamEventDecoder.TEMPLATE_ID) {
                depthDiffStreamEventDecoder.wrap(buf, header.encodedLength(),
                        header.blockLength(), header.version());

                out.println(depthDiffStreamEventDecoder);
            }
            out.printf("templateId=%d len=%d%n",
                    header.templateId(), len);
            out.flush();
        }
    }
}
