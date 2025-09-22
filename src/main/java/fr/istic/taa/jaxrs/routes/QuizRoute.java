package fr.istic.taa.jaxrs.routes;

import fr.istic.taa.jaxrs.dao.QuizDao;
import fr.istic.taa.jaxrs.model.*;
import fr.istic.taa.jaxrs.services.QuizService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.MediaType;

import java.util.List;


@Path("/quizzes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class QuizRoute {

    QuizService quizService;

    // it's mandatory to create a constructor for every layer class, inside it,
    // we initialize the objects that we'll use to access other layers
    // in this case we initialize a QuizService instance
    public QuizRoute() {
        this.quizService = new QuizService(new QuizDao());
    }

    @GET
    public List<Quiz> getAllQuizzes() {
        return quizService.findAll();
    }

    @GET
    @Path("/{id}")
    public Response getQuiz(
            @PathParam("id") Long id
    ) {
        Quiz quiz = quizService.findOne(id);
        if (quiz == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Quiz not found with id: " + id)
                    .build();
        }

        return Response.ok(quiz).build();
    }

    @POST
    public Response createQuiz(Quiz quiz) {
        if (quiz == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalid quiz data")
                    .build();
        }

        quizService.save(quiz);
        return Response.ok("Quizz created:" + quiz.getId()).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateQuiz(
            @PathParam("id") Long id,
            Quiz quiz
    ) {
        Quiz existing = quizService.findOne(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Quiz not found")
                    .build();
        }

        quiz.setId(id);
        Quiz updated = quizService.update(quiz);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteQuiz(
            @PathParam("id") Long id
    ) {
        Quiz existing = quizService.findOne(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Quiz not found")
                    .build();
        }

        quizService.deleteById(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/author/{authorId}")
    public Response getQuizzesByAuthor(
            @PathParam("authorId") Long authorId
    ) {
        List<Quiz> quizzes = quizService.findByAuteur(authorId);
        if (quizzes.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No quizzes found for author " + authorId)
                    .build();
        }

        return Response.ok(quizzes).build();
    }

    @GET
    @Path("/{id}/questions")
    public Response getQuestionsByQuiz(
            @PathParam("id") Long quizId
    ) {
        List<Question> questions = quizService.findQuestionsByQuiz(quizId);
        if (questions.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No questions found for quiz " + quizId)
                    .build();
        }

        return Response.ok(questions).build();
    }

    @GET
    @Path("/{id}/participations")
    public Response getParticipationsByQuiz(
            @PathParam("id") Long quizId
    ) {
        List<Participation> participations = quizService.findParticipationsByQuiz(quizId);
        if (participations.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No participations found for quiz " + quizId)
                    .build();
        }

        return Response.ok(participations).build();
    }

    @POST
    @Path("/author/{authorId}")
    public Response createQuizWithAuthor(
            @PathParam("authorId") Long authorId,
            @QueryParam("title") String title,
            @QueryParam("description") String description
    ) {
        Quiz quiz = quizService.createQuiz(authorId, title, description);
        if (quiz == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Failed to create quiz")
                    .build();
        }

        return Response.ok("User with id:" + authorId + " created the quiz with id:" + quiz.getId()).build();
    }

    @POST
    @Path("/{id}/questions")
    public Response addQuestionToQuiz(
            @PathParam("id") Long quizId,
            Question question
    ) {
        quizService.addQuestionToQuiz(quizId, question);
        return Response.ok().entity("Question added to quiz " + quizId).build();
    }

    @DELETE
    @Path("/{quizId}/questions/{questionId}")
    public Response removeQuestionFromQuiz(
            @PathParam("quizId") Long quizId,
            @PathParam("questionId") Long questionId
    ) {
        quizService.removeQuestionFromQuiz(quizId, questionId);
        return Response.noContent().build();
    }

}
