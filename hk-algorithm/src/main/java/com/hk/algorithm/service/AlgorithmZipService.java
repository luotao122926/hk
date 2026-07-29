package com.hk.algorithm.service;

import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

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
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * 算法执行目录 ZIP 服务，负责安全压缩、解压和受控临时目录清理。
 *
 * @author hk
 * @date 2026-07-29 09:31:17
 */
@Service
public class AlgorithmZipService {

    /**
     * 将目录中的普通文件压缩到指定 ZIP 文件并保留相对目录结构。
     *
     * @param sourceDirectory 待压缩目录
     * @param archivePath ZIP 文件路径
     * @throws IOException 目录遍历或压缩写入失败时抛出
     */
    public void createArchive(Path sourceDirectory, Path archivePath) throws IOException {
        Path source = sourceDirectory.toAbsolutePath().normalize();
        if (!Files.isDirectory(source, LinkOption.NOFOLLOW_LINKS)) {
            throw new ServiceException("待压缩算法目录不存在: " + source);
        }
        Path archive = archivePath.toAbsolutePath().normalize();
        Files.createDirectories(archive.getParent());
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
     * 将 ZIP 文件安全解压到指定目录，拒绝越过目标目录的条目。
     *
     * @param archivePath ZIP 文件路径
     * @param targetDirectory 目标目录
     * @throws IOException ZIP 读取或文件写入失败时抛出
     */
    public void extractArchive(Path archivePath, Path targetDirectory) throws IOException {
        Path target = targetDirectory.toAbsolutePath().normalize();
        Files.createDirectories(target);
        try (ZipInputStream inputStream = new ZipInputStream(
                new BufferedInputStream(Files.newInputStream(archivePath)), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = inputStream.getNextEntry()) != null) {
                Path destination = target.resolve(entry.getName()).normalize();
                if (!destination.startsWith(target)) {
                    throw new ServiceException("算法归档包含非法路径: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(destination);
                } else {
                    Files.createDirectories(destination.getParent());
                    Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
                }
                inputStream.closeEntry();
            }
        }
    }

    /**
     * 递归删除受控临时目录，不跟随符号链接。
     *
     * @param directory 待删除目录
     * @throws IOException 目录遍历或删除失败时抛出
     */
    public void deleteDirectory(Path directory) throws IOException {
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
