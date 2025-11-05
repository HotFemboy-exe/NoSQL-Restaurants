package com.mycompany.restaurants_252389;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import java.util.ArrayList;
import java.util.Arrays;
import org.bson.Document;

/**
 * asignacion de restaurantes
 *
 * @author gatog
 */
public class Restaurants_252389 {

    /**
     * metodo main para manipular la base de datos
     *
     * @param args
     */
    public static void main(String[] args) {
        //conexion del cliente y de las colecciones
        MongoClient cliente = MongoClients.create("mongodb://localhost:27017/");
        MongoDatabase db = cliente.getDatabase("restaurantsDB");
        MongoCollection<Document> col = db.getCollection("restaurants");

        //1. Insertar un solo documento
        Document document = new Document();
        document.append("name", "Café de la Plaza");
        document.append("stars", 4.3);
        document.append("categories", Arrays.asList(new String[]{"Café", "Postres", "Desayuno"}));
        col.insertOne(document);
        System.out.println("insertando un restaurante...");

        //2. Insertar varios documentos adicionales
        ArrayList<Document> list = new ArrayList<>();

        list.add(new Document("name", "Espresso Express")
                .append("stars", 4.8)
                .append("categories", Arrays.asList(new String[]{"Café", "Rápido", "Takeaway"}))
        );
        list.add(new Document("name", "The Tea House")
                .append("stars", 3.9)
                .append("categories", Arrays.asList(new String[]{"Té", "Infusiones", "Postres"}))
        );
        list.add(new Document("name", "Morning Brew")
                .append("stars", 4.0)
                .append("categories", Arrays.asList(new String[]{"Café", "Desayuno", "Bakery"}))
        );
        col.insertMany(list);
        System.out.println("insertando varios restaurantes...");

        //3. Filtros para mostrar
        System.out.println("Documentos con stars >= 4.5.");
        for (Document d : col.find(Filters.gte("stars", 4.5))) {
            System.out.println(d.toJson());
        }

        System.out.println("Documentos cuyo nombre contiene \"Café\".");
        for (Document d : col.find(Filters.regex("name", "Café"))) {
            System.out.println(d.toJson());
        }

        System.out.println("Documentos con categories que incluyan \"Postres\".");
        for (Document d : col.find(Filters.in("categories", Arrays.asList("Postres")))) {
            System.out.println(d.toJson());
        }

        System.out.println("Documentos con stars entre 3 y 4.3.");
        for (Document d : col.find(Filters.and(Filters.gte("stars", 3), Filters.lte("stars", 4.3)))) {
            System.out.println(d.toJson());
        }

        System.out.println("Documentos cuyo nombre empieza con \"T\".");
        for (Document d : col.find(Filters.regex("name", "^T"))) {
            System.out.println(d.toJson());
        }

        //4. Updates
        System.out.println("actualizando las estrellas de \"Morning Brew\".");
        col.updateOne(Filters.eq("name", "Morning Brew"), Updates.set("stars", 4.5));

        System.out.println("Incrementar stars +0.2 para documentos con categories que contengan \"Bakery\" o \"Desayuno\".");
        col.updateMany(Filters.in("categories", Arrays.asList("Bakery", "Desayuno")), Updates.inc("stars", 0.2));
        
        System.out.println("Agregar campos phone = \"555-111-2222\" y open = true a \"Café de la Plaza\".");
        col.updateOne(Filters.eq("name", "Café de la Plaza"), Updates.set("phone", "555-111-2222"));
        col.updateOne(Filters.eq("name", "Café de la Plaza"), Updates.set("open", true));
        
        //5. deletes
        System.out.println("Eliminar documento con name = \"Espresso Express\".");
        col.deleteOne(Filters.eq("name", "Espresso Express"));
        
        System.out.println("Eliminar todos los documentos con stars < 4.");
        col.deleteMany(Filters.lt("stars", 4));
        
        System.out.println("Eliminar documentos con categories que contengan \"Takeaway\" o \"Infusiones\".");
        col.deleteMany(Filters.in("categories", Arrays.asList("Takeaway", "Infusiones")));
    }
}
