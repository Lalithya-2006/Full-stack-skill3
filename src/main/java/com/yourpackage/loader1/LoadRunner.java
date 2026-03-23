package com.yourpackage.loader1;

import org.hibernate.Session;

import com.yourpackage.util.HibernateUtil;
import com.yourpackage.loader.ProductDataLoader;

public class LoadRunner {

    public static void main(String[] args) {

        Session session = HibernateUtil.getSessionFactory().openSession();

        ProductDataLoader.loadSampleProducts(session);

        session.close();

        System.out.println("Data loaded successfully!");
    }
}