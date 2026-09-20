package com.hk.job.core.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.function.Consumer;

/**
 * Job 日志、脚本和失败回调文件处理工具。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public final class JobFileUtils {

    /**
     * 流复制缓冲区大小。
     */
    private static final int BUFFER_SIZE = 8192;

    /**
     * 禁止实例化工具类。
     */
    private JobFileUtils() {
    }

    /**
     * 创建目录及缺失的父目录。
     *
     * @param directory 目录
     * @throws IOException 创建失败时抛出
     */
    public static void createDirectories(File directory) throws IOException {
        if (directory == null) {
            return;
        }
        if (directory.exists()) {
            if (!directory.isDirectory()) {
                throw new IllegalStateException("路径不是目录：" + directory.getPath());
            }
            return;
        }
        Files.createDirectories(directory.toPath());
    }

    /**
     * 判断文件是否存在。
     *
     * @param path 文件路径
     * @return 是否存在
     */
    public static boolean exists(String path) {
        return path != null && Files.exists(Path.of(path));
    }

    /**
     * 判断文件对象是否为目录。
     *
     * @param file 文件对象
     * @return 是否为目录
     */
    public static boolean isDirectory(File file) {
        return file != null && Files.isDirectory(file.toPath());
    }

    /**
     * 递归删除文件或目录。
     *
     * @param file 文件或目录
     * @return 删除成功时返回真
     */
    public static boolean delete(File file) {
        if (file == null || !file.exists()) {
            return true;
        }
        File[] children = file.isDirectory() ? file.listFiles() : null;
        if (children != null) {
            for (File child : children) {
                if (!delete(child)) {
                    return false;
                }
            }
        }
        try {
            Files.delete(file.toPath());
            return true;
        } catch (NoSuchFileException exception) {
            return true;
        } catch (AccessDeniedException exception) {
            return file.delete();
        } catch (IOException exception) {
            throw new IllegalStateException("删除文件失败：" + file.getPath(), exception);
        }
    }

    /**
     * 以 UTF-8 覆盖写入文本，并自动创建父目录。
     *
     * @param path 文件路径
     * @param content 文本内容
     * @throws IOException 写入失败时抛出
     */
    public static void writeString(String path, String content) throws IOException {
        if (content == null) {
            return;
        }
        Path target = prepareFile(path);
        Files.writeString(target, content, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /**
     * 读取 UTF-8 文本；文件不存在时返回空值。
     *
     * @param path 文件路径
     * @return 文件内容或空值
     * @throws IOException 读取失败时抛出
     */
    public static String readString(String path) throws IOException {
        if (!exists(path)) {
            return null;
        }
        return Files.readString(Path.of(path), StandardCharsets.UTF_8);
    }

    /**
     * 按 UTF-8 写入多行文本，每个元素后追加系统换行符。
     *
     * @param path 文件路径
     * @param lines 文本行
     * @param append 是否追加
     * @throws IOException 写入失败时抛出
     */
    public static void writeLines(String path, Iterable<?> lines, boolean append) throws IOException {
        if (lines == null || !lines.iterator().hasNext()) {
            return;
        }
        Path target = prepareFile(path);
        StandardOpenOption[] options = append
                ? new StandardOpenOption[]{StandardOpenOption.CREATE, StandardOpenOption.APPEND}
                : new StandardOpenOption[]{StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING};
        try (BufferedWriter writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8, options)) {
            for (Object line : lines) {
                if (line != null) {
                    writer.write(line.toString());
                }
                writer.write(System.lineSeparator());
            }
        }
    }

    /**
     * 逐行读取 UTF-8 文件；文件不存在时直接返回。
     *
     * @param path 文件路径
     * @param consumer 行消费者
     * @throws IOException 读取失败时抛出
     */
    public static void readLines(String path, Consumer<String> consumer) throws IOException {
        if (!exists(path)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(Path.of(path), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                consumer.accept(line);
            }
        }
    }

    /**
     * 复制输入流到输出流，并按参数决定关闭范围。
     *
     * @param input 输入流
     * @param output 输出流
     * @param closeInput 是否关闭输入流
     * @param closeOutput 是否关闭输出流
     * @return 复制字节数
     * @throws IOException 复制失败时抛出
     */
    public static int copy(InputStream input, OutputStream output, boolean closeInput, boolean closeOutput)
            throws IOException {
        if (input == null || output == null) {
            throw new IllegalArgumentException("输入流和输出流不能为空");
        }
        try {
            int count = 0;
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
                count += read;
            }
            output.flush();
            return count;
        } finally {
            if (closeInput) {
                input.close();
            }
            if (closeOutput) {
                output.close();
            }
        }
    }

    /**
     * 校验路径并创建缺失的父目录。
     *
     * @param path 文件路径
     * @return 文件路径对象
     * @throws IOException 创建父目录失败时抛出
     */
    private static Path prepareFile(String path) throws IOException {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("文件路径不能为空");
        }
        Path target = Path.of(path);
        Path parent = target.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (Files.exists(target) && !Files.isRegularFile(target)) {
            throw new IllegalStateException("路径不是文件：" + path);
        }
        return target;
    }
}
