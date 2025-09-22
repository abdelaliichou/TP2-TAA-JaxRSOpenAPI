package fr.istic.taa.jaxrs.dao;

import fr.istic.taa.jaxrs.dao.generic.AbstractJpaDao;
import fr.istic.taa.jaxrs.model.Participation;

import java.util.List;

public class ParticipationDao extends AbstractJpaDao<Long, Participation> implements fr.istic.taa.jaxrs.facade.ParticipationDao {

    // TODO same db communication logic as the playerDao class

    public ParticipationDao() {
        super(Participation.class);
    }

    @Override
    public List<Participation> findByPlayer(Long playerId) {
        return List.of();
    }

    @Override
    public List<Participation> findByQuiz(Long quizId) {
        return List.of();
    }

    @Override
    public int calculateScore(Long participationId) {
        return 0;
    }
}
