package fr.istic.taa.jaxrs.facade;


import fr.istic.taa.jaxrs.model.Participation;
import fr.istic.taa.jaxrs.model.Player;
import fr.istic.taa.jaxrs.model.Quiz;

import java.io.Serializable;
import java.util.List;

public interface PlayerDao<K, T extends Serializable> {

    Player findByEmail(String email);

    List<Quiz> findQuizByPlayer(Long playerId);

    List<Participation> findParticipationsByPlayer(Long playerId);

    boolean authenticate(String email);

}
