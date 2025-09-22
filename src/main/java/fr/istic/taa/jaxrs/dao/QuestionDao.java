package fr.istic.taa.jaxrs.dao;


import fr.istic.taa.jaxrs.dao.generic.AbstractJpaDao;
import fr.istic.taa.jaxrs.model.Question;
import fr.istic.taa.jaxrs.model.Response;

import java.util.List;

public class QuestionDao extends AbstractJpaDao<Long, Question> implements fr.istic.taa.jaxrs.facade.QuestionDao {

    // TODO same db communication logic as the playerDao class

    public QuestionDao() {
        super(Question.class);
    }

    @Override
    public List<Question> findByQuiz(Long quizId) {
        return List.of();
    }

    @Override
    public List<Response> findResponsesByQuestion(Long questionId) {
        return List.of();
    }

    @Override
    public void addResponseToQuestion(Long questionId, Response response) {}

    @Override
    public void removeResponseFromQuestion(Long questionId, Long responseId) {}

    @Override
    public boolean checkAnswer(Long questionId, Long responseId) {
        return false;
    }
}
