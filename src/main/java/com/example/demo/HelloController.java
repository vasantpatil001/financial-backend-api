package com.example.demo;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class HelloController {

    // ✅ Test API
    @GetMapping("/")
    public String home() {
        return "Backend Running...";
    }

    // ✅ CREATE (POST)
    @PostMapping("/addUser")
    public String addUser(@RequestBody User user) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            Map<String, Object> data = new HashMap<>();
            data.put("name", user.getName());
            data.put("age", user.getAge());

            db.collection("users").add(data);

            return "User Added Successfully";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }

    // ✅ READ (GET)
    @GetMapping("/getUsers")
    public List<Map<String, Object>> getUsers() {
        List<Map<String, Object>> list = new ArrayList<>();

        try {
            Firestore db = FirestoreClient.getFirestore();

            ApiFuture<QuerySnapshot> future = db.collection("users").get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            for (QueryDocumentSnapshot doc : documents) {
                Map<String, Object> data = doc.getData();
                data.put("id", doc.getId()); // 🔥 important
                list.add(data);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ✅ UPDATE (PUT)
    @PutMapping("/updateUser/{id}")
    public String updateUser(@PathVariable String id, @RequestBody User user) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            Map<String, Object> data = new HashMap<>();
            data.put("name", user.getName());
            data.put("age", user.getAge());

            db.collection("users").document(id).set(data, SetOptions.merge());

            return "User Updated Successfully";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error updating user";
        }
    }

    // ✅ DELETE
    @DeleteMapping("/deleteUser/{id}")
    public String deleteUser(@PathVariable String id) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            db.collection("users").document(id).delete();

            return "User Deleted Successfully";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error deleting user";
        }
    }
    @GetMapping("/totalUsers")
    public String totalUsers() {
        try {
            Firestore db = FirestoreClient.getFirestore();

            ApiFuture<QuerySnapshot> future = db.collection("users").get();
            int count = future.get().size();

            return "Total Users: " + count;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }
    @GetMapping("/searchUsers")
    public Object searchUsers(@RequestParam String name) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            List<Map<String, Object>> list = new ArrayList<>();

            ApiFuture<QuerySnapshot> future =
                    db.collection("users")
                            .whereEqualTo("name", name)
                            .get();

            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            for (QueryDocumentSnapshot doc : documents) {
                Map<String, Object> data = doc.getData();
                data.put("id", doc.getId()); // optional
                list.add(data);
            }

            return list;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error searching users";
        }
    }
    @GetMapping("/users/page")
    public Object getUsersPage(@RequestParam int limit) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            ApiFuture<QuerySnapshot> future =
                    db.collection("users")
                            .limit(limit)
                            .get();

            List<Map<String, Object>> list = new ArrayList<>();

            for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                Map<String, Object> data = doc.getData();
                data.put("id", doc.getId());
                list.add(data);
            }

            return list;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }
    @PostMapping("/addRecord")
    public String addRecord(@RequestBody Record record) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            Map<String, Object> data = new HashMap<>();
            data.put("type", record.getType());
            data.put("amount", record.getAmount());
            data.put("category", record.getCategory());
            data.put("date", record.getDate());

            db.collection("records").add(data);

            return "Record Added";

        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }
    @GetMapping("/getRecords")
    public Object getRecords() {
        try {
            Firestore db = FirestoreClient.getFirestore();

            List<Map<String, Object>> list = new ArrayList<>();

            ApiFuture<QuerySnapshot> future = db.collection("records").get();

            for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                Map<String, Object> data = doc.getData();
                data.put("id", doc.getId());
                list.add(data);
            }

            return list;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }
    @GetMapping("/dashboard")
    public Object dashboard() {
        try {
            Firestore db = FirestoreClient.getFirestore();

            ApiFuture<QuerySnapshot> future = db.collection("records").get();

            double income = 0;
            double expense = 0;

            for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                String type = doc.getString("type");
                double amount = doc.getDouble("amount");

                if (type.equals("income")) {
                    income += amount;
                } else {
                    expense += amount;
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("totalIncome", income);
            result.put("totalExpense", expense);
            result.put("balance", income - expense);

            return result;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }
    @GetMapping("/records/date")
    public Object getByDate(@RequestParam String date) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            ApiFuture<QuerySnapshot> future =
                    db.collection("records")
                            .whereEqualTo("date", date)
                            .get();

            List<Map<String, Object>> list = new ArrayList<>();

            for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                Map<String, Object> data = doc.getData();
                data.put("id", doc.getId());
                list.add(data);
            }

            return list;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }
}