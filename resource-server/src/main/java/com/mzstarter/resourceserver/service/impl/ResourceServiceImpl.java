package com.mzstarter.resourceserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.exception.BusinessException;
import com.mzstarter.resourceserver.entity.Resource;
import com.mzstarter.resourceserver.entity.dto.ResourceDTO;
import com.mzstarter.resourceserver.entity.query.ResourceQuery;
import com.mzstarter.resourceserver.entity.vo.ResourceVO;
import com.mzstarter.resourceserver.mapper.ResourceMapper;
import com.mzstarter.resourceserver.service.ResourceService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 资源Service实现
 */
@Slf4j
@Service
public class ResourceServiceImpl extends ServiceImpl<ResourceMapper, Resource> implements ResourceService {

    @Value("${spring.file.upload.path:D:/project/learn-platform/uploads}")
    private String uploadPath;

    @Value("${server.port:8805}")
    private String serverPort;

    // 允许的文件扩展名
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg",
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt",
            "mp4", "avi", "mov", "wmv", "flv", "mkv", "webm",
            "mp3", "wav", "flac", "aac",
            "zip", "rar", "7z", "tar", "gz"
    );

    // 文件类型映射
    private static final Map<String, String> EXTENSION_TYPE_MAP = new HashMap<String, String>() {{
        // 图片
        put("jpg", "image"); put("jpeg", "image"); put("png", "image");
        put("gif", "image"); put("bmp", "image"); put("webp", "image"); put("svg", "image");
        // 文档
        put("pdf", "document"); put("doc", "document"); put("docx", "document");
        put("xls", "document"); put("xlsx", "document");
        put("ppt", "document"); put("pptx", "document"); put("txt", "document");
        // 视频
        put("mp4", "video"); put("avi", "video"); put("mov", "video");
        put("wmv", "video"); put("flv", "video"); put("mkv", "video"); put("webm", "video");
        // 音频
        put("mp3", "audio"); put("wav", "audio"); put("flac", "audio"); put("aac", "audio");
        // 压缩包
        put("zip", "archive"); put("rar", "archive"); put("7z", "archive");
        put("tar", "archive"); put("gz", "archive");
    }};

    // 类型图标映射
    private static final Map<String, String> TYPE_ICON_MAP = new HashMap<String, String>() {{
        put("image", "🖼️"); put("document", "📄"); put("video", "🎬");
        put("audio", "🎵"); put("archive", "📦"); put("other", "📎");
    }};

    // 类型文本映射
    private static final Map<String, String> TYPE_TEXT_MAP = new HashMap<String, String>() {{
        put("image", "图片"); put("document", "文档"); put("video", "视频");
        put("audio", "音频"); put("archive", "压缩包"); put("other", "其他");
    }};

    @PostConstruct
    public void init() {
        // 初始化上传目录
        try {
            Path path = Paths.get(uploadPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("创建上传目录: {}", uploadPath);
            }
        } catch (IOException e) {
            log.error("创建上传目录失败: {}", e.getMessage());
        }
    }

    @Override
    public PageResult<ResourceVO> pageList(ResourceQuery query) {
        Page<Resource> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(Resource::getName, query.getKeyword())
                    .or()
                    .like(Resource::getOriginalName, query.getKeyword())
            );
        }

        // 类型筛选
        if (StringUtils.hasText(query.getType())) {
            wrapper.eq(Resource::getType, query.getType());
        }

        // 分类筛选
        if (StringUtils.hasText(query.getCategory())) {
            wrapper.eq(Resource::getCategory, query.getCategory());
        }

        // 上传者筛选
        if (query.getUploaderId() != null) {
            wrapper.eq(Resource::getUploaderId, query.getUploaderId());
        }

        // 按创建时间倒序
        wrapper.orderByDesc(Resource::getCreateTime);

        Page<Resource> result = page(page, wrapper);

        List<ResourceVO> voList = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        return new PageResult<>(voList, result.getTotal(),
                query.getPageNum(), query.getPageSize());
    }

    @Override
    public ResourceVO getDetail(Long id) {
        Resource resource = getById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        return toVO(resource);
    }

    @Override
    public Long addResource(ResourceDTO dto) {
        Resource resource = new Resource();
        BeanUtils.copyProperties(dto, resource);

        if (resource.getDownloadCount() == null) {
            resource.setDownloadCount(0);
        }

        save(resource);
        return resource.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> uploadResource(MultipartFile file, String category,
                                               Long uploaderId, String uploaderName) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }

        // 获取原始文件名
        String originalName = file.getOriginalFilename();
        if (!StringUtils.hasText(originalName)) {
            originalName = "unknown";
        }

        // 获取文件扩展名
        String extension = getFileExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new BusinessException("不支持的文件类型: " + extension);
        }

        // 生成新文件名
        String newFileName = generateFileName(extension);
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativePath = datePath + "/" + newFileName;

        // 创建日期目录
        Path dirPath = Paths.get(uploadPath, datePath);
        try {
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
        } catch (IOException e) {
            throw new BusinessException("创建目录失败: " + e.getMessage());
        }

        // 保存文件
        Path filePath = Paths.get(uploadPath, relativePath);
        try {
            file.transferTo(filePath.toFile());
            log.info("文件上传成功: {}", filePath);
        } catch (IOException e) {
            throw new BusinessException("文件保存失败: " + e.getMessage());
        }

        // 判断文件类型
        String type = EXTENSION_TYPE_MAP.getOrDefault(extension.toLowerCase(), "other");

        // 构建访问URL
        String url = "/uploads/" + relativePath;

        // 保存到数据库
        Resource resource = new Resource();
        resource.setName(StringUtils.hasText(originalName) ? originalName.substring(0, Math.min(originalName.lastIndexOf('.'), 200)) : newFileName);
        resource.setOriginalName(originalName);
        resource.setUrl(url);
        resource.setType(type);
        resource.setSize(file.getSize());
        resource.setExtension(extension.toLowerCase());
        resource.setUploaderId(uploaderId);
        resource.setUploaderName(uploaderName);
        resource.setCategory(StringUtils.hasText(category) ? category : "未分类");
        resource.setDownloadCount(0);

        // 图片类型生成缩略图URL（实际项目可生成缩略图）
        if ("image".equals(type)) {
            resource.setThumbnail(url);
        }

        save(resource);

        // 返回上传结果
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("id", resource.getId());
        result.put("name", resource.getName());
        result.put("url", url);
        result.put("originalName", originalName);
        result.put("type", type);
        result.put("size", file.getSize());
        result.put("sizeFormatted", formatFileSize(file.getSize()));
        result.put("extension", extension);

        return result;
    }

    @Override
    public void updateResource(Long id, ResourceDTO dto) {
        Resource resource = getById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }

        if (StringUtils.hasText(dto.getName())) {
            resource.setName(dto.getName());
        }
        if (StringUtils.hasText(dto.getCategory())) {
            resource.setCategory(dto.getCategory());
        }
        if (StringUtils.hasText(dto.getDescription())) {
            resource.setDescription(dto.getDescription());
        }
        if (StringUtils.hasText(dto.getThumbnail())) {
            resource.setThumbnail(dto.getThumbnail());
        }

        updateById(resource);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResource(Long id) {
        Resource resource = getById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }

        // 删除物理文件
        if (StringUtils.hasText(resource.getUrl())) {
            String filePath = uploadPath + resource.getUrl().replace("/uploads", "");
            try {
                Files.deleteIfExists(Paths.get(filePath));
                log.info("删除文件: {}", filePath);
            } catch (IOException e) {
                log.warn("删除文件失败: {}", e.getMessage());
            }
        }

        removeById(id);
    }

    @Override
    public void incrementDownloadCount(Long id) {
        int rows = baseMapper.incrementDownloadCount(id);
        if (rows == 0) {
            throw new BusinessException("资源不存在");
        }
    }

    @Override
    public List<String> getAllCategories() {
        return baseMapper.selectAllCategories();
    }

    @Override
    public List<String> getAllTypes() {
        return baseMapper.selectAllTypes();
    }

    @Override
    public long countTotal() {
        return count();
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<String, Object>();
        stats.put("total", count());

        // 按类型统计
        Map<String, Long> typeCount = new LinkedHashMap<String, Long>();
        typeCount.put("image", countByType("image"));
        typeCount.put("document", countByType("document"));
        typeCount.put("video", countByType("video"));
        typeCount.put("audio", countByType("audio"));
        typeCount.put("archive", countByType("archive"));
        typeCount.put("other", countByType("other"));
        stats.put("typeCount", typeCount);

        // 总大小
        long totalSize = list().stream()
                .filter(r -> r.getSize() != null)
                .mapToLong(Resource::getSize)
                .sum();
        stats.put("totalSize", totalSize);
        stats.put("totalSizeFormatted", formatFileSize(totalSize));

        return stats;
    }

    private long countByType(String type) {
        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Resource::getType, type);
        return count(wrapper);
    }

    /**
     * 实体转VO
     */
    private ResourceVO toVO(Resource resource) {
        ResourceVO vo = new ResourceVO();
        BeanUtils.copyProperties(resource, vo);

        if (resource.getSize() != null) {
            vo.setSizeFormatted(formatFileSize(resource.getSize()));
        }

        vo.setTypeText(TYPE_TEXT_MAP.getOrDefault(resource.getType(), "其他"));
        vo.setTypeIcon(TYPE_ICON_MAP.getOrDefault(resource.getType(), "📎"));

        return vo;
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (!StringUtils.hasText(filename)) {
            return "";
        }
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0 && lastDot < filename.length() - 1) {
            return filename.substring(lastDot + 1).toLowerCase();
        }
        return "";
    }

    /**
     * 生成唯一文件名
     */
    private String generateFileName(String extension) {
        return UUID.randomUUID().toString().replace("-", "") + "." + extension;
    }
}