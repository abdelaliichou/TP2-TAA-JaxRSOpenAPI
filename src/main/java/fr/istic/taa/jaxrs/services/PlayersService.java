package fr.istic.taa.jaxrs.services;


import fr.istic.taa.jaxrs.facade.PlayerDao;
import fr.istic.taa.jaxrs.model.Participation;
import fr.istic.taa.jaxrs.model.Player;
import fr.istic.taa.jaxrs.model.Quiz;

import java.util.List;

public class PlayersService implements PlayerDao {

    // TODO create & add exceptions to every unwanted return
    // TODO create & add transactions logic with the entity manager

    private final fr.istic.taa.jaxrs.dao.PlayerDao playerDao;

    // it's mandatory to create a constructor for every layer class, inside it,
    // we initialize the objects that we'll use to access other layers
    // in this case we initialize a PlayerDao instance
    public PlayersService(fr.istic.taa.jaxrs.dao.PlayerDao playerDao) {
        this.playerDao = playerDao;
    }
    
    public Player findOne(Long id) {
        if (id == null) {
            return null;
        }

        return playerDao.findOne(id);
    }

    public List<Player> findAll() {
        return playerDao.findAll();
    }

    public void save(Player entity) {
        if (entity == null) {
            return;
        }

        playerDao.save(entity);
    }

    public Player update(Player entity) {
        if (entity == null) {
            return null;
        }

        return playerDao.update(entity);
    }

    public void delete(Player entity) {
        if (entity == null) {
            return;
        }

        playerDao.delete(entity);
    }

    public void deleteById(Long entityId) {
        if (entityId == null) {
            return;
        }

        playerDao.deleteById(entityId);
    }

    @Override
    public Player findByEmail(String email) {
        if (email == null || email.isEmpty()) {
            return null;
        }

        return playerDao.findByEmail(email);
    }

    @Override
    public List<Quiz> findQuizByPlayer(Long playerId) {
        if (playerId == null) {
            return List.of();
        }

        return playerDao.findQuizByPlayer(playerId);
    }

    @Override
    public List<Participation> findParticipationsByPlayer(Long playerId) {
        if (playerId == null) {
            return List.of();
        }

        return playerDao.findParticipationsByPlayer(playerId);
    }

    @Override
    public boolean authenticate(String email) {
        if (email == null || email.isEmpty()) {
            System.out.println("Login failed for email: " + email);
            return false;
        }

        return playerDao.authenticate(email);
    }
}
