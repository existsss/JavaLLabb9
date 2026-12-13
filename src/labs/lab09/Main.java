package labs.lab09;

import labs.common.CopyTest;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.file.*;
import static java.nio.file.StandardOpenOption.*;

public class Main {
    static void sync(Path source, Path target) throws Exception {
        try (FileChannel in = FileChannel.open(source, READ);
             FileChannel out = FileChannel.open(target, CREATE, WRITE, TRUNCATE_EXISTING)) {
            ByteBuffer block = ByteBuffer.allocate(65536);
            while (in.read(block) != -1) {
                block.flip();
                while (block.hasRemaining()) out.write(block);
                block.clear();
            }
        }
    }

    static void async(Path source, Path target) throws Exception {
        try (AsynchronousFileChannel in = AsynchronousFileChannel.open(source, READ);
             AsynchronousFileChannel out = AsynchronousFileChannel.open(target, CREATE, WRITE, TRUNCATE_EXISTING)) {
            ByteBuffer buffer = ByteBuffer.allocate(65536);
            long position = 0;
            while (in.read(buffer, position).get() != -1) {
                buffer.flip();
                while (buffer.hasRemaining()) position += out.write(buffer, position).get();
                buffer.clear();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Синхронный FileChannel и два асинхронных канала");
        CopyTest.run("09", Main::sync, Main::async);
    }
}
