package com.hk.common.file.utils;

import com.hk.common.core.exception.ServiceException;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * 文件归档与目录处理工具。
 *
 * @author hk
 * @date 2026-08-28 14:30:00
 */
public final class FileArchiveUtils {

    /**
     * 禁止实例化文件归档工具类。
     */
    private FileArchiveUtils() {
    }

    /**
     * 将目录中的普通文件压缩为ZIP文件并保留相对路径。
     *
     * @param sourceDirectory 待压缩目录
     * @param archivePath     ZIP文件路径
     * @throws IOException 目录遍历或归档写入失败时抛出
     */
    public static void createZip(Path sourceDirectory, Path archivePath) throws IOException {
        Path source = sourceDirectory.toAbsolutePath().normalize();
        if (!Files.isDirectory(source, LinkOption.NOFOLLOW_LINKS)) {
            throw new ServiceException("待压缩目录不存在: " + source);
        }
        Path archive = archivePath.toAbsolutePath().normalize();
        Path archiveParent = archive.getParent();
        if (archiveParent != null) {
            Files.createDirectories(archiveParent);
        }
        try (Stream<Path> paths = Files.walk(source);
             ZipOutputStream outputStream = new ZipOutputStream(
                     new BufferedOutputStream(Files.newOutputStream(archive)), StandardCharsets.UTF_8)) {
            Iterator<Path> iterator = paths.iterator();
            while (iterator.hasNext()) {
                Path file = iterator.next().toAbsolutePath().normalize();
                if (!file.startsWith(source) || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
                    continue;
                }
                String entryName = source.relativize(file).toString().replace('\\', '/');
                if (entryName.isBlank() || entryName.startsWith("../")) {
                    continue;
                }
                outputStream.putNextEntry(new ZipEntry(entryName));
                Files.copy(file, outputStream);
                outputStream.closeEntry();
            }
            outputStream.finish();
        }
    }

    /**
     * 将指定文件列表压缩为ZIP文件，并保留文件相对于源目录的路径。
     *
     * @param sourceDirectory 文件所属源目录
     * @param files           待压缩文件列表
     * @param archivePath     ZIP文件路径
     * @throws IOException 文件校验或归档写入失败时抛出
     */
    public static void createZip(Path sourceDirectory, List<Path> files, Path archivePath) throws IOException {
        Path source = sourceDirectory.toAbsolutePath().normalize();
        if (!Files.isDirectory(source, LinkOption.NOFOLLOW_LINKS)) {
            throw new ServiceException("待压缩目录不存在: " + source);
        }
        Path archive = archivePath.toAbsolutePath().normalize();
        Path archiveParent = archive.getParent();
        if (archiveParent != null) {
            Files.createDirectories(archiveParent);
        }
        try (ZipOutputStream outputStream = new ZipOutputStream(
                new BufferedOutputStream(Files.newOutputStream(archive)), StandardCharsets.UTF_8)) {
            for (Path candidate : files) {
                if (candidate == null) {
                    continue;
                }
                Path file = candidate.toAbsolutePath().normalize();
                if (!file.startsWith(source) || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
                    throw new ServiceException("待压缩文件不在源目录中: " + candidate);
                }
                String entryName = source.relativize(file).toString().replace('\\', '/');
                if (entryName.isBlank() || entryName.startsWith("../")) {
                    throw new ServiceException("待压缩文件路径不合法: " + candidate);
                }
                outputStream.putNextEntry(new ZipEntry(entryName));
                Files.copy(file, outputStream);
                outputStream.closeEntry();
            }
            outputStream.finish();
        }
    }

    /**
     * 将ZIP文件安全解压到指定目录。
     *
     * @param archivePath     ZIP文件路径
     * @param targetDirectory 目标目录
     * @throws IOException ZIP读取或文件写入失败时抛出
     */
    public static void extractZip(Path archivePath, Path targetDirectory) throws IOException {
        Path archive = archivePath.toAbsolutePath().normalize();
        if (!Files.isRegularFile(archive, LinkOption.NOFOLLOW_LINKS)) {
            throw new ServiceException("ZIP归档文件不存在: " + archive);
        }
        Path target = targetDirectory.toAbsolutePath().normalize();
        Files.createDirectories(target);
        try (ZipInputStream inputStream = new ZipInputStream(
                new BufferedInputStream(Files.newInputStream(archive)), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = inputStream.getNextEntry()) != null) {
                Path destination = target.resolve(entry.getName()).normalize();
                if (!destination.startsWith(target)) {
                    throw new ServiceException("ZIP归档包含非法路径: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(destination);
                } else {
                    Path destinationParent = destination.getParent();
                    if (destinationParent != null) {
                        Files.createDirectories(destinationParent);
                    }
                    Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
                }
                inputStream.closeEntry();
            }
        }
    }

    /**
     * 递归删除目录且不跟随符号链接。
     *
     * @param directory 待删除目录
     * @throws IOException 目录遍历或删除失败时抛出
     */
    public static void deleteDirectory(Path directory) throws IOException {
        Path target = directory.toAbsolutePath().normalize();
        if (!Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(target)) {
            Iterator<Path> iterator = paths.sorted(Comparator.reverseOrder()).iterator();
            while (iterator.hasNext()) {
                Files.deleteIfExists(iterator.next());
            }
        }
    }
}
