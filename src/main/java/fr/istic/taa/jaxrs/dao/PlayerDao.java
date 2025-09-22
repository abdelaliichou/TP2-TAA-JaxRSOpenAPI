package fr.istic.taa.jaxrs.dao;


import fr.istic.taa.jaxrs.dao.generic.AbstractJpaDao;
import fr.istic.taa.jaxrs.model.Participation;
import fr.istic.taa.jaxrs.model.Player;
import fr.istic.taa.jaxrs.utils.Queries;
import fr.istic.taa.jaxrs.model.Quiz;

import java.util.List;

public class PlayerDao extends AbstractJpaDao<Long, Player> implements fr.istic.taa.jaxrs.facade.PlayerDao {

    // it's mandatory to create a constructor for every layer class, inside it,
    // we initialize the objects that we'll use to access other layers
    // in this case we initialize a Player instance
    public PlayerDao() {
        super(Player.class);
    }

    // TODO add custom queries to access ou db as we want

    @Override
    public Player findByEmail(String email) {
        try {
            return entityManager.createQuery(
                    Queries.playerFindByEmail,
                    Player.class
            ).setParameter(
                    "email",
                    email
            ).getSingleResult();
        } catch (Exception e) {
            return null;
        }

    }

    @Override
    public List<Quiz> findQuizByPlayer(Long playerId) {
        return entityManager.createQuery(
                Queries.playerFindQuizByPlayer,
                Quiz.class
        ).setParameter(
                "playerId",
                playerId
        ).getResultList();
    }

    @Override
    public List<Participation> findParticipationsByPlayer(Long playerId) {
        return entityManager.createQuery(
                Queries.playerFindParticipationsByPlayer,
                Participation.class
        ).setParameter(
                "playerId",
                playerId
        ).getResultList();
    }

    @Override
    public boolean authenticate(String email) {
        return entityManager.createQuery(
                Queries.playerAuthenticate,
                Long.class
        ).setParameter(
                "email",
                email
        ).getSingleResult() > 0;
    }

}
