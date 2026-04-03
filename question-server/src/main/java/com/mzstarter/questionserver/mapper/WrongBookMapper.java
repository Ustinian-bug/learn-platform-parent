package com.mzstarter.questionserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mzstarter.questionserver.entity.WrongBook;
import org.apache.ibatis.annotations.Mapper;

/**
 * 错题本Mapper
 */
@Mapper
public interface WrongBookMapper extends BaseMapper<WrongBook> {
}
