package com.klu;

import java.util.List;
import javax.persistence.criteria.*;

import org.hibernate.Session;

public class App {

    public static void main(String[] args) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        CriteriaBuilder cb = session.getCriteriaBuilder();

        /* ===============================
           1. FETCH ALL PRODUCTS
        =============================== */
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);
        cq.select(root);

        List<Product> products = session.createQuery(cq).getResultList();
        System.out.println("All Products:");
        products.forEach(p -> System.out.println(p.getName()));

        /* ===============================
           2. FILTER (PRICE > 2000)
        =============================== */
        cq.where(cb.greaterThan(root.get("price"), 2000.0));
        List<Product> filtered = session.createQuery(cq).getResultList();
        System.out.println("\nProducts with Price > 2000:");
        filtered.forEach(p -> System.out.println(p.getName()));

        /* ===============================
           3. SORT BY PRICE DESC
        =============================== */
        cq.orderBy(cb.desc(root.get("price")));
        List<Product> sorted = session.createQuery(cq).getResultList();
        System.out.println("\nProducts Sorted by Price (DESC):");
        sorted.forEach(p ->
            System.out.println(p.getName() + " - " + p.getPrice())
        );

        /* ===============================
           4. PAGINATION (FIRST 3)
        =============================== */
        List<Product> page = session.createQuery(cq)
                .setFirstResult(0)
                .setMaxResults(3)
                .getResultList();

        System.out.println("\nFirst 3 Products:");
        page.forEach(p -> System.out.println(p.getName()));

        /* ===============================
           5. AGGREGATE (COUNT)
        =============================== */
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Product> countRoot = countQuery.from(Product.class);
        countQuery.select(cb.count(countRoot));

        Long count = session.createQuery(countQuery).getSingleResult();
        System.out.println("\nTotal Products Count: " + count);

        session.close();
    }
}
