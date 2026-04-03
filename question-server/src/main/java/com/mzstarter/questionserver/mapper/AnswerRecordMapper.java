package com.mzstarter.questionserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mzstarter.questionserver.entity.AnswerRecord;
import com.mzstarter.questionserver.entity.vo.AnswerRecordDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 答题记录Mapper
 */
@Mapper
public interface AnswerRecordMapper extends BaseMapper<AnswerRecord> {

    /**
     * 获取用户的详细答题记录（关联题目信息）
     */
    @Select("SELECT ar.*, q.content as question_content, q.type as question_type, q.category " +
            "FROM answer_record ar " +
            "LEFT JOIN question q ON ar.question_id = q.id " +
            "WHERE ar.user_id = #{userId} AND ar.deleted = 0 " +
            "ORDER BY ar.create_time DESC")
    List<AnswerRecordDetailVO> selectUserAnswerRecords(@Param("userId") Long userId);

    /**
     * 分页查询用户答题记录
     */
    @Select("SELECT ar.*, q.content as question_content, q.type as question_type, q.category " +
            "FROM answer_record ar " +
            "LEFT JOIN question q ON ar.question_id = q.id " +
            "WHERE ar.user_id = #{userId} AND ar.deleted = 0 " +
            "ORDER BY ar.create_time DESC")
    Page<AnswerRecordDetailVO> selectUserAnswerRecordsPage(Page<AnswerRecordDetailVO> page, @Param("userId") Long userId);
}
