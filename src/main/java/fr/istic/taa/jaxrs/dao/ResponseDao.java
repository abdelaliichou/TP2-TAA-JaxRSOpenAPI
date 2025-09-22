package fr.istic.taa.jaxrs.dao;


import fr.istic.taa.jaxrs.dao.generic.AbstractJpaDao;
import fr.istic.taa.jaxrs.model.Response;

import java.util.List;

public class ResponseDao extends AbstractJpaDao<Long, Response> implements fr.istic.taa.jaxrs.facade.ResponseDao {

    // TODO same db communication logic as the playerDao class

    public ResponseDao() {
        super(Response.class);
    }

    @Override
    public List<Response> findByQuestion(Long questionId) {
        return List.of();
    }

    @Override
    public List<Response> findCorrectResponsesByQuestion(Long questionId) {
        return List.of();
    }
}
