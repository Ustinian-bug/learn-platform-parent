package com.mzstarter.questionserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mzstarter.common.core.PageResult;
import com.mzstarter.common.exception.BusinessException;
import com.mzstarter.questionserver.entity.AnswerRecord;
import com.mzstarter.questionserver.entity.Question;
import com.mzstarter.questionserver.entity.WrongBook;
import com.mzstarter.questionserver.entity.dto.AnswerRecordDTO;
import com.mzstarter.questionserver.entity.dto.QuestionDTO;
import com.mzstarter.questionserver.entity.query.QuestionQuery;
import com.mzstarter.questionserver.entity.vo.AnswerRecordDetailVO;
import com.mzstarter.questionserver.entity.vo.AnswerResultVO;
import com.mzstarter.questionserver.entity.vo.PracticeHistoryVO;
import com.mzstarter.questionserver.entity.vo.QuestionVO;
import com.mzstarter.questionserver.mapper.AnswerRecordMapper;
import com.mzstarter.questionserver.mapper.QuestionMapper;
import com.mzstarter.questionserver.mapper.WrongBookMapper;
import com.mzstarter.questionserver.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 题目Service实现
 */
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    private final AnswerRecordMapper answerRecordMapper;
    private final WrongBookMapper wrongBookMapper;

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
    @Transactional(rollbackFor = Exception.class)
    public AnswerResultVO submitBatchAnswers(Long userId, List<AnswerRecordDTO> records) {
        if (userId == null || records == null || records.isEmpty()) {
            throw new BusinessException("参数错误");
        }

        AnswerResultVO result = new AnswerResultVO();
        List<Long> wrongQuestionIds = new ArrayList<>();
        int totalTime = 0;
        int easyCorrect = 0, easyWrong = 0;
        int mediumCorrect = 0, mediumWrong = 0;
        int hardCorrect = 0, hardWrong = 0;

        for (AnswerRecordDTO dto : records) {
            Question question = getById(dto.getQuestionId());
            if (question == null) continue;

            // 写入答题记录
            AnswerRecord record = new AnswerRecord();
            record.setUserId(userId);
            record.setQuestionId(dto.getQuestionId());
            record.setQuestionType(question.getType());
            record.setCategory(question.getCategory());
            record.setUserAnswer(dto.getUserAnswer());
            record.setCorrectAnswer(question.getAnswer());
            record.setIsCorrect(dto.getIsCorrect());
            record.setTimeCost(dto.getTimeCost() != null ? dto.getTimeCost() : 0);
            record.setScore(dto.getIsCorrect() == 1 ? 100 : 0);
            record.setExplanation(question.getExplanation());
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());
            record.setDeleted(0);
            answerRecordMapper.insert(record);

            // 累计耗时
            totalTime += (dto.getTimeCost() != null ? dto.getTimeCost() : 0);

            if (dto.getIsCorrect() == 1) {
                // 正确
                if (question.getDifficulty() != null) {
                    if (question.getDifficulty() == 1) easyCorrect++;
                    else if (question.getDifficulty() == 2) mediumCorrect++;
                    else if (question.getDifficulty() == 3) hardCorrect++;
                }
            } else {
                // 错误：写入错题本
                wrongQuestionIds.add(dto.getQuestionId());
                if (question.getDifficulty() != null) {
                    if (question.getDifficulty() == 1) easyWrong++;
                    else if (question.getDifficulty() == 2) mediumWrong++;
                    else if (question.getDifficulty() == 3) hardWrong++;
                }

                // 更新或插入错题本
                LambdaQueryWrapper<WrongBook> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(WrongBook::getUserId, userId)
                        .eq(WrongBook::getQuestionId, dto.getQuestionId());
                WrongBook exist = wrongBookMapper.selectOne(wrapper);
                if (exist != null) {
                    exist.setWrongCount(exist.getWrongCount() + 1);
                    exist.setLastWrongTime(LocalDateTime.now());
                    wrongBookMapper.updateById(exist);
                } else {
                    WrongBook wb = new WrongBook();
                    wb.setUserId(userId);
                    wb.setQuestionId(dto.getQuestionId());
                    wb.setCategory(question.getCategory());
                    wb.setWrongCount(1);
                    wb.setLastWrongTime(LocalDateTime.now());
                    wb.setMastered(0);
                    wb.setCreateTime(LocalDateTime.now());
                    wb.setUpdateTime(LocalDateTime.now());
                    wb.setDeleted(0);
                    wrongBookMapper.insert(wb);
                }
            }

            // 增加题目使用次数
            question.setUseCount(question.getUseCount() + 1);
            updateById(question);
        }

        int correctCount = easyCorrect + mediumCorrect + hardCorrect;
        int wrongCount = easyWrong + mediumWrong + hardWrong;
        int total = correctCount + wrongCount;

        result.setCorrectCount(correctCount);
        result.setWrongCount(wrongCount);
        result.setTotalCount(total);
        result.setCorrectRate(total > 0 ? (int) Math.round(correctCount * 100.0 / total) : 0);
        result.setTotalTime(totalTime);
        result.setAvgTime(total > 0 ? totalTime / total : 0);
        result.setEasyCorrect(easyCorrect);
        result.setEasyWrong(easyWrong);
        result.setMediumCorrect(mediumCorrect);
        result.setMediumWrong(mediumWrong);
        result.setHardCorrect(hardCorrect);
        result.setHardWrong(hardWrong);
        result.setWrongQuestionIds(wrongQuestionIds);

        return result;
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

    @Override
    public void addFavorite(Long userId, Long questionId) {
        // 检查题目是否存在
        Question question = getById(questionId);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        // 这里暂时不实现收藏表的插入，因为需要单独处理
        // 前端会记住收藏状态，即使后端未实现
    }

    @Override
    public void removeFavorite(Long userId, Long questionId) {
        // TODO: 删除收藏记录
    }

    @Override
    public PageResult<QuestionVO> getFavorites(Long userId, int pageNum, int pageSize) {
        // TODO: 实现从收藏表查询
        // 暂时返回空列表
        return new PageResult<>(new ArrayList<>(), 0L, pageNum, pageSize);
    }

    @Override
    public PageResult<QuestionVO> getWrongQuestions(Long userId, int pageNum, int pageSize) {
        Page<WrongBook> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<WrongBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongBook::getUserId, userId)
                .eq(WrongBook::getDeleted, 0)
                .orderByDesc(WrongBook::getLastWrongTime);
        
        Page<WrongBook> result = wrongBookMapper.selectPage(page, wrapper);
        
        // 转换wrongBook中的questionId为QuestionVO
        List<QuestionVO> voList = new ArrayList<>();
        for (WrongBook wb : result.getRecords()) {
            Question q = getById(wb.getQuestionId());
            if (q != null) {
                QuestionVO vo = toVO(q);
                // 附加错题本信息
                vo.setWrongCount(wb.getWrongCount());
                vo.setMastered(wb.getMastered());
                voList.add(vo);
            }
        }
        
        return new PageResult<>(voList, result.getTotal(), pageNum, pageSize);
    }

    /**
     * 从错题本移除（删除）
     */
    @Override
    public void removeWrongQuestion(Long userId, Long questionId) {
        LambdaQueryWrapper<WrongBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongBook::getUserId, userId)
                .eq(WrongBook::getQuestionId, questionId);
        WrongBook wb = wrongBookMapper.selectOne(wrapper);
        if (wb != null) {
            wb.setDeleted(1);
            wrongBookMapper.updateById(wb);
        }
    }

    /**
     * 标记错题为已掌握
     */
    @Override
    public void markMastered(Long userId, Long questionId, Integer mastered) {
        LambdaQueryWrapper<WrongBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongBook::getUserId, userId)
                .eq(WrongBook::getQuestionId, questionId);
        WrongBook wb = wrongBookMapper.selectOne(wrapper);
        if (wb != null) {
            wb.setMastered(mastered);
            wrongBookMapper.updateById(wb);
        }
    }

    @Override
    public PageResult<PracticeHistoryVO> getPracticeHistory(Long userId, int pageNum, int pageSize) {
        // 按答题时间分组统计（同一天的合并为一条）
        LambdaQueryWrapper<AnswerRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnswerRecord::getUserId, userId)
                .eq(AnswerRecord::getDeleted, 0)
                .orderByDesc(AnswerRecord::getCreateTime);
        
        Page<AnswerRecord> page = new Page<>(pageNum, pageSize);
        Page<AnswerRecord> result = answerRecordMapper.selectPage(page, wrapper);
        
        // 按日期分组
        Map<String, List<AnswerRecord>> groupedByDate = result.getRecords().stream()
                .collect(Collectors.groupingBy(record -> {
                    if (record.getCreateTime() == null) return "未知";
                    return record.getCreateTime().toLocalDate().toString();
                }));
        
        List<PracticeHistoryVO> voList = new ArrayList<>();
        long totalRecords = 0;
        
        for (Map.Entry<String, List<AnswerRecord>> entry : groupedByDate.entrySet()) {
            List<AnswerRecord> dayRecords = entry.getValue();
            int correct = 0, wrong = 0, time = 0;
            String category = "";
            
            for (AnswerRecord record : dayRecords) {
                if (record.getIsCorrect() != null && record.getIsCorrect() == 1) {
                    correct++;
                } else {
                    wrong++;
                }
                time += (record.getTimeCost() != null ? record.getTimeCost() : 0);
                if (category.isEmpty() && record.getCategory() != null) {
                    category = record.getCategory();
                }
            }
            
            PracticeHistoryVO vo = new PracticeHistoryVO();
            vo.setId(Long.parseLong(entry.getKey().replace("-", "")));
            vo.setUserId(userId);
            vo.setCategory(category);
            vo.setTotalCount(correct + wrong);
            vo.setCorrectCount(correct);
            vo.setWrongCount(wrong);
            vo.setCorrectRate(vo.getTotalCount() > 0 ? (correct * 100 / vo.getTotalCount()) : 0);
            vo.setTotalTime(time);
            // 取该组第一条的时间
            if (!dayRecords.isEmpty() && dayRecords.get(0).getCreateTime() != null) {
                // atStartOfDay() 是 LocalDate 的方法，需先转 LocalDate
                vo.setCreateTime(dayRecords.get(0).getCreateTime().toLocalDate().atStartOfDay());
            }
            voList.add(vo);
            totalRecords += vo.getTotalCount();
        }
        
        return new PageResult<>(voList, (long) groupedByDate.size(), pageNum, pageSize);
    }

    @Override
    public PageResult<AnswerRecordDetailVO> getAnswerRecordDetails(Long userId, Integer isCorrect, int pageNum, int pageSize) {
        // 使用 AnswerRecord 的 Page（因为 mapper 查询的是 AnswerRecord）
        Page<AnswerRecord> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<AnswerRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnswerRecord::getUserId, userId)
               .eq(AnswerRecord::getDeleted, 0);
        
        if (isCorrect != null) {
            wrapper.eq(AnswerRecord::getIsCorrect, isCorrect);
        }
        wrapper.orderByDesc(AnswerRecord::getCreateTime);
        
        Page<AnswerRecord> result = answerRecordMapper.selectPage(page, wrapper);
        
        // 转换为 VO
        List<AnswerRecordDetailVO> voList = result.getRecords().stream().map(ar -> {
            AnswerRecordDetailVO vo = new AnswerRecordDetailVO();
            vo.setId(ar.getId());
            vo.setUserId(ar.getUserId());
            vo.setQuestionId(ar.getQuestionId());
            vo.setUserAnswer(ar.getUserAnswer());
            vo.setCorrectAnswer(ar.getCorrectAnswer());
            vo.setIsCorrect(ar.getIsCorrect());
            vo.setTimeCost(ar.getTimeCost());
            vo.setScore(ar.getScore());
            vo.setExplanation(ar.getExplanation());
            vo.setCreateTime(ar.getCreateTime());
            
            // 查询题目信息
            Question q = getById(ar.getQuestionId());
            if (q != null) {
                vo.setQuestionContent(q.getContent());
                vo.setQuestionType(String.valueOf(q.getType()));
                vo.setCategory(q.getCategory());
            }
            
            return vo;
        }).collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), pageNum, pageSize);
    }
}
