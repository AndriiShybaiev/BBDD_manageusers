package com.bd.manageusers.service;

import com.bd.manageusers.model.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.search.mapper.orm.Search;
import org.hibernate.search.mapper.orm.session.SearchSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserSearchService {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(readOnly = true)
    public void executeQueries() {
        SearchSession searchSession = Search.session(entityManager);
        query1(searchSession);
        query2(searchSession);
        query3(searchSession);
        query4(searchSession);
    }

    private void query1(SearchSession searchSession) {
        List<Usuario> users = searchSession.search(Usuario.class)
                .where(f -> f.match().field("nombre").matching("Laura"))
                .fetchAllHits();
        printResults("Query 1 - nombre Laura", users);
    }

    private void query2(SearchSession searchSession) {
        List<Usuario> users = searchSession.search(Usuario.class)
                .where(f -> f.bool()
                        .must(f.match().field("nombre").matching("Jaime"))
                        .must(f.wildcard().field("apellidos").matching("*a*")))
                .fetchAllHits();
        printResults("Query 2 - nombre Jaime y apellido con a", users);
    }

    private void query3(SearchSession searchSession) {
        List<Usuario> users = searchSession.search(Usuario.class)
                .where(f -> f.match().field("apellidos").matching("García").fuzzy(2))
                .fetchAllHits();
        printResults("Query 3 - variantes de García (hasta 2 ediciones)", users);
    }

    private void query4(SearchSession searchSession) {
        List<Usuario> users = searchSession.search(Usuario.class)
                .where(f -> f.prefix().field("email").matching("jaime"))
                .fetchHits(5);
        printResults("Query 4 - primeros 5 emails con prefijo jaime", users);
    }

    private void printResults(String title, List<Usuario> users) {
        System.out.printf("%n%s: %d resultados%n", title, users.size());
        users.forEach(user -> System.out.printf("%d - %s %s <%s>%n",
                user.getId(), user.getNombre(), user.getApellidos(), user.getEmail()));
    }
}
