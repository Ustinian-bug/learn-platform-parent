package com.mzstarter.resourceserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mzstarter.resourceserver.entity.Resource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 资源Mapper
 */
@Mapper
public interface ResourceMapper extends BaseMapper<Resource> {
    
    /**
     * 获取所有分类
     */
    @Select("SELECT DISTINCT category FROM resource WHERE deleted = 0 AND category IS NOT NULL")
    List<String> selectAllCategories();
    
    /**
     * 获取所有资源类型
     */
    @Select("SELECT DISTINCT type FROM resource WHERE deleted = 0 AND type IS NOT NULL")
    List<String> selectAllTypes();
}
