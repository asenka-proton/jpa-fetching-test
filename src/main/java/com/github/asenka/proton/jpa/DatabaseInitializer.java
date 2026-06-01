package com.github.asenka.proton.jpa;

import com.github.asenka.proton.jpa.entity.Article;
import com.github.asenka.proton.jpa.entity.Comment;
import com.github.asenka.proton.jpa.entity.User;
import com.github.asenka.proton.jpa.repository.ArticleRepository;
import com.github.asenka.proton.jpa.repository.CommentRepository;
import com.github.asenka.proton.jpa.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;

    // Injection des propriétés (assurez-vous d'avoir un fichier application.properties avec ces clés)
    private final int userCount;
    private final int articleCount;
    private final int commentCount;

    // Constructeur pour injecter les valeurs depuis application.properties
    public DatabaseInitializer(UserRepository userRepository,
                               ArticleRepository articleRepository,
                               CommentRepository commentRepository,
                               @Value("${app.init.user-count:5}") int userCount,
                               @Value("${app.init.article-count:20}") int articleCount,
                               @Value("${app.init.comment-count:50}") int commentCount) {
        this.userRepository = userRepository;
        this.articleRepository = articleRepository;
        this.commentRepository = commentRepository;
        this.userCount = userCount;
        this.articleCount = articleCount;
        this.commentCount = commentCount;
    }

    @Override
    public void run(String... args) {
        // Vérifier si la DB est déjà peuplée pour éviter de dupliquer à chaque redémarrage
        if (userRepository.count() > 0) {
            log.info("La base de données semble déjà initialisée. Ignorant l'initialisation.");
            return;
        }

        log.info("=== Démarrage de l'initialisation de la base de données ===");
        log.info("Génération de {} utilisateurs, {} articles et {} commentaires...", userCount, articleCount, commentCount);

        Random random = new Random();
        List<String> adjectives = List.of("Super", "Incroyable", "Nouveau", "Secret", "Final", "Premier", "Dernier", "Épique");
        List<String> nouns = List.of("Guide", "Astuce", "Tutoriel", "Histoire", "Analyse", "Rapport", "Test", "Découverte");
        List<String> comments = List.of("Très intéressant !", "Merci pour le partage.", "Je suis d'accord.", "Peux-tu approfondir ?", "Excellent travail.", "Cela m'a aidé.");
        // 1. Création des Users
        List<User> users = new ArrayList<>();
        for (int i = 0; i < userCount; i++) {
            User user = new User();
            user.setUsername("user_" + (i + 1));
            user.setEmail("user" + (i + 1) + "@example.com");
            users.add(user);
        }
        userRepository.saveAll(users);
        log.info("{} utilisateurs créés.", users.size());

        // 2. Création des Articles
        List<Article> articles = new ArrayList<>();
        for (int i = 0; i < articleCount; i++) {
            Article article = new Article();
            article.setTitle(adjectives.get(random.nextInt(adjectives.size())) + " " + nouns.get(random.nextInt(nouns.size())) + " #" + (i + 1));
            article.setContent("Ceci est le contenu aléatoire de l'article numéro " + (i + 1) + ". Lorem ipsum dolor sit amet...");

            // Assigner un auteur aléatoire
            User author = users.get(random.nextInt(users.size()));
            article.setAuthor(author);

            // Ajouter l'article à la liste de l'auteur (gestion bidirectionnelle)
            author.getArticles().add(article);

            articles.add(article);
        }
        articleRepository.saveAll(articles);
        log.info("{} articles créés.", articles.size());

        // 3. Création des Comments
        List<Comment> commentsList = new ArrayList<>();
        for (int i = 0; i < commentCount; i++) {
            Comment comment = new Comment();
            comment.setContent(comments.get(random.nextInt(comments.size())) + " (ID: " + (i + 1) + ")");

            // Choisir un article et un utilisateur aléatoires
            Article targetArticle = articles.get(random.nextInt(articles.size()));
            User targetUser = users.get(random.nextInt(users.size()));

            comment.setArticle(targetArticle);
            comment.setAuthor(targetUser);

            // Gestion bidirectionnelle
            targetArticle.getComments().add(comment);
            targetUser.getComments().add(comment);

            commentsList.add(comment);
        }
        commentRepository.saveAll(commentsList);
        log.info("{} commentaires créés.", commentsList.size());
        log.info("=== Initialisation terminée avec succès ! ===");
    }
}