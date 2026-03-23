package com.yourpackage.demo;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import com.yourpackage.entity.Product;
import com.yourpackage.util.HibernateUtil;
public class HQLDemo {
	public static void main(String[] args) {

        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();

        try {

            // 🔹 Sorting
            sortProductsByPriceAscending(session);
            sortProductsByPriceDescending(session);
            sortProductsByQuantityDescending(session);

            // 🔹 Pagination
            getFirstThreeProducts(session);
            getNextThreeProducts(session);

            // 🔹 Aggregates
            countTotalProducts(session);
            countProductsInStock(session);
            countProductsByDescription(session);
            findMinMaxPrice(session);

            // 🔹 GROUP BY
            groupProductsByDescription(session);
            groupProductsWithAggregation(session);

            // 🔹 Filtering
            filterProductsByPriceRange(session, 20.0, 100.0);

            // 🔹 LIKE Queries
            findProductsStartingWith(session, "D");
            findProductsEndingWith(session, "p");
            findProductsContaining(session, "Desk");
            findProductsByNameLength(session, 5);

        } finally {
            session.close();
            factory.close();
        }
    }

    // 🔹 Sort Ascending
    public static void sortProductsByPriceAscending(Session session) {
        String hql = "FROM Product p ORDER BY p.price ASC";
        Query<Product> query = session.createQuery(hql, Product.class);
        List<Product> list = query.list();

        System.out.println("\n--- Price ASC ---");
        list.forEach(System.out::println);
    }

    // 🔹 Sort Descending
    public static void sortProductsByPriceDescending(Session session) {
        String hql = "FROM Product p ORDER BY p.price DESC";
        Query<Product> query = session.createQuery(hql, Product.class);
        List<Product> list = query.list();

        System.out.println("\n--- Price DESC ---");
        list.forEach(System.out::println);
    }

    // 🔹 Sort by Quantity
    public static void sortProductsByQuantityDescending(Session session) {
        String hql = "FROM Product p ORDER BY p.quantity DESC";
        Query<Product> query = session.createQuery(hql, Product.class);
        List<Product> list = query.list();

        System.out.println("\n--- Quantity DESC ---");
        for (Product p : list) {
            System.out.println(p.getName() + " - " + p.getQuantity());
        }
    }

    // 🔹 Pagination (First 3)
    public static void getFirstThreeProducts(Session session) {
        String hql = "FROM Product";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setFirstResult(0);
        query.setMaxResults(3);

        List<Product> list = query.list();

        System.out.println("\n--- First 3 Products ---");
        list.forEach(System.out::println);
    }

    // 🔹 Pagination (Next 3)
    public static void getNextThreeProducts(Session session) {
        String hql = "FROM Product";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setFirstResult(3);
        query.setMaxResults(3);

        List<Product> list = query.list();

        System.out.println("\n--- Next 3 Products ---");
        list.forEach(System.out::println);
    }

    // 🔹 Count Total
    public static void countTotalProducts(Session session) {
        String hql = "SELECT COUNT(p) FROM Product p";
        Query<Long> query = session.createQuery(hql, Long.class);
        Long count = query.uniqueResult();

        System.out.println("\nTotal Products: " + count);
    }

    // 🔹 Count In Stock
    public static void countProductsInStock(Session session) {
        String hql = "SELECT COUNT(p) FROM Product p WHERE p.quantity > 0";
        Query<Long> query = session.createQuery(hql, Long.class);
        Long count = query.uniqueResult();

        System.out.println("Products In Stock: " + count);
    }

    // 🔹 Group Count
    public static void countProductsByDescription(Session session) {
        String hql = "SELECT p.description, COUNT(p) FROM Product p GROUP BY p.description";
        Query<Object[]> query = session.createQuery(hql, Object[].class);

        List<Object[]> list = query.list();

        System.out.println("\n--- Count by Category ---");
        for (Object[] row : list) {
            System.out.println(row[0] + " : " + row[1]);
        }
    }

    // 🔹 Min & Max Price
    public static void findMinMaxPrice(Session session) {
        String hql = "SELECT MIN(p.price), MAX(p.price) FROM Product p";
        Query<Object[]> query = session.createQuery(hql, Object[].class);

        Object[] result = query.uniqueResult();

        System.out.println("\nMin Price: " + result[0]);
        System.out.println("Max Price: " + result[1]);
    }

    // 🔹 Group Display
    public static void groupProductsByDescription(Session session) {
        String hql = "SELECT p.description, p.name, p.price FROM Product p ORDER BY p.description";
        Query<Object[]> query = session.createQuery(hql, Object[].class);

        List<Object[]> list = query.list();

        System.out.println("\n--- Grouped Products ---");

        String current = "";
        for (Object[] row : list) {
            String desc = (String) row[0];

            if (!desc.equals(current)) {
                System.out.println("\n" + desc);
                current = desc;
            }

            System.out.println("  " + row[1] + " - $" + row[2]);
        }
    }

    // 🔹 Group with Aggregation
    public static void groupProductsWithAggregation(Session session) {
        String hql = "SELECT p.description, COUNT(p), AVG(p.price), SUM(p.quantity) FROM Product p GROUP BY p.description";
        Query<Object[]> query = session.createQuery(hql, Object[].class);

        List<Object[]> list = query.list();

        System.out.println("\n--- Category Stats ---");

        for (Object[] row : list) {
            System.out.println("\n" + row[0]);
            System.out.println("Count: " + row[1]);
            System.out.println("Avg Price: " + row[2]);
            System.out.println("Total Qty: " + row[3]);
        }
    }

    // 🔹 Price Range Filter
    public static void filterProductsByPriceRange(Session session, double min, double max) {
        String hql = "FROM Product p WHERE p.price BETWEEN :min AND :max";
        Query<Product> query = session.createQuery(hql, Product.class);

        query.setParameter("min", min);
        query.setParameter("max", max);

        List<Product> list = query.list();

        System.out.println("\n--- Price Between " + min + " and " + max + " ---");
        list.forEach(p -> System.out.println(p.getName() + " - $" + p.getPrice()));
    }

    // 🔹 LIKE - Starts With
    public static void findProductsStartingWith(Session session, String prefix) {
        String hql = "FROM Product p WHERE p.name LIKE :pattern";
        Query<Product> query = session.createQuery(hql, Product.class);

        query.setParameter("pattern", prefix + "%");

        List<Product> list = query.list();

        System.out.println("\nStarts with " + prefix);
        list.forEach(p -> System.out.println(p.getName()));
    }

    // 🔹 LIKE - Ends With
    public static void findProductsEndingWith(Session session, String suffix) {
        String hql = "FROM Product p WHERE p.name LIKE :pattern";
        Query<Product> query = session.createQuery(hql, Product.class);

        query.setParameter("pattern", "%" + suffix);

        List<Product> list = query.list();

        System.out.println("\nEnds with " + suffix);
        list.forEach(p -> System.out.println(p.getName()));
    }

    // 🔹 LIKE - Contains
    public static void findProductsContaining(Session session, String text) {
        String hql = "FROM Product p WHERE p.name LIKE :pattern";
        Query<Product> query = session.createQuery(hql, Product.class);

        query.setParameter("pattern", "%" + text + "%");

        List<Product> list = query.list();

        System.out.println("\nContains " + text);
        list.forEach(p -> System.out.println(p.getName()));
    }

    // 🔹 Length Filter
    public static void findProductsByNameLength(Session session, int length) {
        String hql = "FROM Product p WHERE LENGTH(p.name) = :len";
        Query<Product> query = session.createQuery(hql, Product.class);

        query.setParameter("len", length);

        List<Product> list = query.list();

        System.out.println("\nName length = " + length);
        list.forEach(p -> System.out.println(p.getName()));
    }
}
