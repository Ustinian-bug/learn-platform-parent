package com.mzstarter.questionserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.exception.BusinessException;
import com.mzstarter.questionserver.entity.Question;
import com.mzstarter.questionserver.entity.dto.QuestionDTO;
import com.mzstarter.questionserver.entity.query.QuestionQuery;
import com.mzstarter.questionserver.entity.vo.QuestionVO;
import com.mzstarter.questionserver.mapper.QuestionMapper;
import com.mzstarter.questionserver.service.QuestionService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 题目Service实现
 */
@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    @Override
    public PageResult<QuestionVO> pageList(QuestionQuery query) {
        Page<Question> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like(Question::getContent, query.getKeyword());
        }
        
        // 类型筛选
        if (query.getType() != null) {
            wrapper.eq(Question::getType, query.getType());
        }
        
        // 分类筛选
        if (StringUtils.hasText(query.getCategory())) {
            wrapper.eq(Question::getCategory, query.getCategory());
        }
        
        // 难度筛选
        if (query.getDifficulty() != null) {
            wrapper.eq(Question::getDifficulty, query.getDifficulty());
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(Question::getCreateTime);
        
        Page<Question> result = page(page, wrapper);
        
        List<QuestionVO> voList = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), 
                query.getPageNum(), query.getPageSize());
    }

    @Override
    public QuestionVO getDetail(Long id) {
        Question question = getById(id);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        return toVO(question);
    }

    @Override
    public Long addQuestion(QuestionDTO dto) {
        Question question = new Question();
        BeanUtils.copyProperties(dto, question);
        
        // 设置默认值
        if (question.getUseCount() == null) {
            question.setUseCount(0);
        }
        if (question.getDifficulty() == null) {
            question.setDifficulty(1);
        }
        if (question.getType() == null) {
            question.setType(1);
        }
        
        save(question);
        return question.getId();
    }

    @Override
    public void updateQuestion(Long id, QuestionDTO dto) {
        Question question = getById(id);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        
        if (StringUtils.hasText(dto.getContent())) {
            question.setContent(dto.getContent());
        }
        if (StringUtils.hasText(dto.getAnswer())) {
            question.setAnswer(dto.getAnswer());
        }
        if (StringUtils.hasText(dto.getOptions())) {
            question.setOptions(dto.getOptions());
        }
        if (dto.getType() != null) {
            question.setType(dto.getType());
        }
        if (StringUtils.hasText(dto.getCategory())) {
            question.setCategory(dto.getCategory());
        }
        if (StringUtils.hasText(dto.getTags())) {
            question.setTags(dto.getTags());
        }
        if (dto.getDifficulty() != null) {
            question.setDifficulty(dto.getDifficulty());
        }
        if (StringUtils.hasText(dto.getExplanation())) {
            question.setExplanation(dto.getExplanation());
        }
        
        updateById(question);
    }

    @Override
    public void deleteQuestion(Long id) {
        Question question = getById(id);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        removeById(id);
    }

    @Override
    public List<String> getAllCategories() {
        return baseMapper.selectAllCategories();
    }

    @Override
    public List<QuestionVO> getRandomQuestions(String category, int count) {
        List<Question> questions;
        if (StringUtils.hasText(category)) {
            questions = baseMapper.selectRandomByCategory(category, count);
        } else {
            // 如果没有指定分类，随机获取所有题目
            LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
            wrapper.last("ORDER BY RAND() LIMIT " + count);
            questions = list(wrapper);
        }
        
        return questions.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public void incrementUseCount(Long id) {
        Question question = getById(id);
        if (question != null) {
            question.setUseCount(question.getUseCount() + 1);
            updateById(question);
        }
    }

    @Override
    public long countTotal() {
        return count();
    }

    @Override
    public List<CategoryCount> countByCategory() {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Question::getCategory);
        wrapper.groupBy(Question::getCategory);
        
        List<Question> questions = list();
        Map<String, Long> categoryMap = questions.stream()
                .filter(q -> q.getCategory() != null)
                .collect(Collectors.groupingBy(Question::getCategory, Collectors.counting()));
        
        List<CategoryCount> result = new ArrayList<>();
        categoryMap.forEach((category, cnt) -> result.add(new CategoryCount(category, cnt)));
        return result;
    }

    /**
     * 实体转VO
     */
    private QuestionVO toVO(Question question) {
        QuestionVO vo = new QuestionVO();
        BeanUtils.copyProperties(question, vo);
        return vo;
    }
}
