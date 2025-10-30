package stageapp;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Tag;
import org.jsoup.select.Elements;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class scrape_fun {
	
	static int cpt=0;
	
	public class Scheduler {
	    public static void scheduleTask() {
	        ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
	        executor.scheduleAtFixedRate(() -> {
	            try {
	            	scrape_fun.executeCode();
	            } catch (Exception e) {
	                e.printStackTrace();
	            }
	        }, 0, 1, TimeUnit.HOURS);
	    }
	}
	
	 public static void executeCode() {
	        try {
	            Elements villes = GET_All_Ville("https://www.marocannuaire.org/Annuaire/");
	            Elements domaines = GET_All_Domaine("https://www.marocannuaire.org/");
	            List<String> activities = GET_All_Activities(GET_All_Domaine_Url("https://www.marocannuaire.org/"));
	            for(String activite:GET_All_Activities(GET_All_Domaine_Url("https://www.marocannuaire.org/"))) {	
	    			System.out.println("activité ======>"+activite);
	    			insertEntreprises(GET_All_Entreprises_Infos(activite));

	    		}
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	
	

	public static List<String> GET_All_Domaine_Url(String url) throws Exception {
	    List<String> domaines = new ArrayList<String>();

	    // Charger la page web
	    Document doc = Jsoup.connect(url).get();

	    // Sélectionner le menu Annuaire et ses liens de niveau supérieur
	    Elements Domaines = doc.select("ul.sub-menu").first().select("> li.menu-item-has-children > a");

	    // Afficher le texte des liens pères de Annuaire
	    for (Element domaine : Domaines) {
	        domaines.add(domaine.attr("href"));
	       // System.out.println(domaine.attr("href"));
	    }

	    return domaines;
	}
	
	public static Elements GET_All_Domaine(String url) throws Exception {
		Elements domaines = new Elements();

	    // Charger la page web
	    Document doc = Jsoup.connect(url).get();

	    // Sélectionner le menu Annuaire et ses liens de niveau supérieur
	    Elements Domaines = doc.select("ul.sub-menu").first().select("> li.menu-item-has-children > a");

	    // Afficher le texte des liens pères de Annuaire
	    for (Element domaine : Domaines) {
	        domaines.add(domaine);
	    }

	    return domaines;
	}
	
	public static Elements GET_All_Ville(String url) throws Exception {
        // Charger la page web
		    Document doc = Jsoup.connect(url).get();

		    // Sélectionner le menu Annuaire et ses liens de niveau supérieur
		    Elements villes = doc.select("div.item-extra-menu > ul > li > a");

		    // Afficher le texte des liens pères de Annuaire
		  /*  for (Element menu : Domaines) {
		        System.out.println(menu.text());
		    }*/

        return villes;
    }
	
	

	public static List<String> GET_All_Activities(List<String> Domaines) throws Exception {
		
	    List<String> activities = new ArrayList<String>();
	    int cpt=0;
	    for (String domaine : Domaines) {
	    // Charger la page web
	    String url = "https://www.marocannuaire.org/"+domaine;
	    Document doc = Jsoup.connect(url).get();

	    // Sélectionner les activités de domaine
	    Elements Activities = doc.select("div.latest-category-info > ul > li > a");
	   
	    // Afficher le texte des liens pères de Annuaire
	  
	    for (Element activity : Activities) {
	       // System.out.println(activity.text());
	        activities.add(activity.text());
	        cpt++;
	    }
	    }
	   // System.out.println(cpt);

	    return activities;
	}
	
	
	
	
	public static void insertVillesToDatabase(String url) throws Exception {
	    // Charger la page web et récupérer toutes les villes
	    Elements villes = GET_All_Ville(url);

	    // Établir une connexion à la base de données
	    Connection conn =getConnection();

	    // Préparer la requête SQL d'insertion des villes
	    PreparedStatement stmt = conn.prepareStatement("INSERT INTO ville (nom) VALUES (?)");
        int cpt=0;
	    // Parcourir la liste des villes et les insérer dans la base de données
	    for (Element ville : villes) {
	        String nomVille = ville.text();
	        stmt.setString(1, nomVille);
	        stmt.executeUpdate();
	        cpt++;
	        System.out.println(cpt);
	    }

	    // Fermer les ressources
	    stmt.close();
	    conn.close();
	}

	
	
	
	public static void insererDomainesDansTable(Elements domaines) {
	    
	    try (Connection conn =getConnection()) {
	        String insertQuery = "INSERT INTO domaine (nom) VALUES (?)";
	        PreparedStatement statement = conn.prepareStatement(insertQuery);
	        
	        for (Element domaine : domaines) {
	            String nomDomaine = domaine.text();

	            statement.setString(1, nomDomaine);
	            statement.executeUpdate();
	        }
	        
	        System.out.println("Domaines insérés avec succès dans la table 'domaine'.");
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}

	
	
	public static Connection getConnection() throws SQLException {
        Connection conn = null;
        String url = "jdbc:mysql://localhost:3306/robot_recruteur";
        String user = "root";
        String password = "anoirzerrik2003";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(url, user, password);
          //  System.out.println("success");

        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Connection failed. Check output console.");
            e.printStackTrace();
        }

        return conn;
    }

	
	public static void insertActivite(List<String> activities) {
	    Connection conn = null;
	    int cpt=0;
	    PreparedStatement stmt = null;
	    try {
	        conn = getConnection();
	        String query = "INSERT INTO activite (nom) VALUES (?)";
	        stmt = conn.prepareStatement(query);
	        for (String activite : activities) {
	        	cpt++;
	        	System.out.println(cpt);
	            stmt.setString(1,activite);
	            stmt.executeUpdate();
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	       try {
			conn.close();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	    }
	}
	
	
	public static Elements GET_All_Entreprises(String Activitie) throws Exception {
	    // Charger la page web
	    String url = "https://www.marocannuaire.org/Annuaire/Activite.php?activite=" + Activitie;
	    Document doc = Jsoup.connect(url).get();

	    // Sélectionner les activités de domaine
	    Elements Entreprises = doc.select("div.content-nowon-newday> h3 > a");

	    // Afficher le texte des liens pères de Annuaire
	    for (Element entreprise : Entreprises) {
	        System.out.println(entreprise.text());
	    }

	    return Entreprises;
	}
	
	
	public static Elements GET_All_Entreprises2(String url) throws Exception {
	    // Charger la page web
	    Document doc = Jsoup.connect(url).get();

	    // Sélectionner les entreprises de la page
	    Elements entreprises = doc.select("div.content-nowon-newday> h3 > a");

	    return entreprises;
	}
	
	public static int getActivityId(String activity) {
	    Connection conn = null;
	    PreparedStatement stmt = null;
	    ResultSet rs = null;
	    int activityId = 0;
	    
	    try {
	        conn = getConnection();
	        String query = "SELECT id FROM activite WHERE nom = ?";
	        stmt = conn.prepareStatement(query);
	        stmt.setString(1, activity);
	        rs = stmt.executeQuery();
	        
	        if (rs.next()) {
	            activityId = rs.getInt("id");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        // Fermer les ressources
	        try {
	            if (rs != null) {
	                rs.close();
	            }
	            if (stmt != null) {
	                stmt.close();
	            }
	            if (conn != null) {
	                conn.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	    
	    return activityId;
	}

	public static int getCityId(String city) {
	    Connection conn = null;
	    PreparedStatement stmt = null;
	    ResultSet rs = null;
	    int cityId = 0;
	    
	    try {
	        conn = getConnection();
	        String query = "SELECT id FROM ville WHERE nom = ?";
	        stmt = conn.prepareStatement(query);
	        stmt.setString(1, city);
	        rs = stmt.executeQuery();
	        
	        if (rs.next()) {
	            cityId = rs.getInt("id");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        // Fermer les ressources
	        try {
	            if (rs != null) {
	                rs.close();
	            }
	            if (stmt != null) {
	                stmt.close();
	            }
	            if (conn != null) {
	                conn.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	    
	    return cityId;
	}
	
	
	public static boolean doesEnterpriseExist(String phone, String name) throws SQLException {
	    Connection conn = getConnection();
	    PreparedStatement stmt = null;
	    ResultSet rs = null;
	    try {
	        String query = "SELECT COUNT(*) FROM entreprise WHERE telephone = ? AND raisonsociale = ?";
	        stmt = conn.prepareStatement(query);
	        stmt.setString(1, phone);
	        stmt.setString(2, name);
	        rs = stmt.executeQuery();
	        rs.next();
	        int count = rs.getInt(1);
	        return count > 0;
	    } finally {
	        if (rs != null) {
	            rs.close();
	        }
	        if (stmt != null) {
	            stmt.close();
	        }
	        if (conn != null) {
	            conn.close();
	        }
	    }
	}


	
	public static List<Entreprise1> GET_All_Entreprises_Infos(String activitie) throws InterruptedException {
	    List<Entreprise1> entreprises = new ArrayList<>();

	    String url = "https://www.marocannuaire.org/Annuaire/Activite.php?activite=" + activitie;
	    Document doc = null;
	    try {
	        doc = Jsoup.connect(url).get();
	    } catch (IOException e) {
	        e.printStackTrace();
	    }

	    Elements entrepriseDivs = doc.select("div.content-nowon-newday");

	    // Configuration du pool de threads avec un nombre fixe de threads
	    int nbThreads = 4; // Nombre de threads utilisés
	    ExecutorService executorService = Executors.newFixedThreadPool(nbThreads);

	    for (Element entrepriseDiv : entrepriseDivs) {
	        executorService.execute(() -> {
	        	String phone = entrepriseDiv.select("p br").first().nextSibling().toString().trim();
	        	String name = entrepriseDiv.select("h3 > a").text();
	            try {
					if (!doesEnterpriseExist(phone, name)) {
					String activity = entrepriseDiv.select("ul > li:nth-child(1)").text();
					String city = entrepriseDiv.select("ul > li:nth-child(2)").text();
					String texte = entrepriseDiv.select("p").first().html();
					// Récupération de l'adresse à partir du texte en utilisant la méthode split
					String address = texte.split("<br>")[0];
					String email = entrepriseDiv.select("p a").first().text();
					String website = entrepriseDiv.select("p a").last().text();
					// Création d'un objet Entreprise avec les informations extraites et ajout à la liste des entreprises
					Entreprise1 entreprise = new Entreprise1(name, getActivityId(activity), phone, email, website, getCityId(city));
					entreprises.add(entreprise);
					}
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
	        });
	    }
	    

	    // Arrêt de l'ajout de nouvelles tâches et attente de la fin de l'exécution des tâches existantes
	    executorService.shutdown();
	    executorService.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);

	    // Trouver le nombre total de pages pour cette activité
	    Elements spans = doc.select("h2.nowon-title > span");
	    Element deuxiemeSpan = spans.get(1);
	    int last_page = Integer.parseInt(deuxiemeSpan.text());
	    int pageSize = 30; // nombre d'entreprises par page
	    int totalPages = (int) Math.ceil((double) last_page / pageSize);

	    // Création d'un nouveau pool de threads pour la récupération des informations des pages suivantes
	    ExecutorService nextPageExecutorService = Executors.newFixedThreadPool(nbThreads);

	    // Parcourir toutes les pages suivantes
	    for (int i = 1; i <= totalPages; i++) {
	        final int pageNumber = i;
	        nextPageExecutorService.execute(() -> {
	            // URL de la page i
	            String url_page = "https://www.marocannuaire.org/Annuaire/Activite.php?pageNum_re_aff_dernier_anscri_index=" + pageNumber + "&activite=" + activitie;
	            Document doc2 = null;
	            try {
	                doc2 = Jsoup.connect(url_page).get();
	            } catch (IOException e) {
	                e.printStackTrace();
	            }
	            // Extraire les infos de la page i
	            Elements entrepriseDivs2 = doc2.select("div.content-nowon-newday");
	            for (Element entrepriseDiv : entrepriseDivs2) {
	            	String phone = entrepriseDiv.select("p br").first().nextSibling().toString().trim();
	            	String name = entrepriseDiv.select("h3 > a").text();
	            	try {
						if (!doesEnterpriseExist(phone, name)) {
						String activity = entrepriseDiv.select("ul > li:nth-child(1)").text();
						String city = entrepriseDiv.select("ul > li:nth-child(2)").text();
						String texte = entrepriseDiv.select("p").first().html();
						// Récupération de l'adresse à partir du texte en utilisant la méthode split
						String address = texte.split("<br>")[0];
						String email = entrepriseDiv.select("p a").first().text();
						String website = entrepriseDiv.select("p a").last().text();
						// Création d'un objet Entreprise avec les informations extraites et ajout à la liste des entreprises
						Entreprise1 entreprise = new Entreprise1(name, getActivityId(activity), phone, email, website, getCityId(city));
						entreprises.add(entreprise);
         }
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
	            }});
	    }

	    // Arrêt de l'ajout de nouvelles tâches pour les pages suivantes
	    nextPageExecutorService.shutdown();
	    nextPageExecutorService.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);

	   // System.out.println(entreprises.size());
	    return entreprises;
	}

	public static void insertEntreprises(List<Entreprise1> entreprises) {
	    Connection conn = null;
	    int cpt = 0;
	    PreparedStatement stmt = null;
	    try {
	        conn = getConnection();
	        String query = "INSERT INTO entreprise (raisonsociale, telephone, email, siteweb, idactivite, idville) VALUES (?, ?, ?, ?, ?, ?)";
	        stmt = conn.prepareStatement(query);
	        for (Entreprise1 entreprise : entreprises) {
	            stmt.setString(1, entreprise.getName());
	            stmt.setString(2, entreprise.getPhone());
	            stmt.setString(3, entreprise.getEmail());
	            stmt.setString(4, entreprise.getSite());
	            stmt.setInt(5, entreprise.getIdActivity());
	            stmt.setInt(6, entreprise.getIdCity());
	            stmt.executeUpdate();
	            cpt++;
	            System.out.println(cpt);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        try {
	            if (stmt != null) {
	                stmt.close();
	            }
	            if (conn != null) {
	                conn.close();
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	}

	
	
	
	public static void main(String[] args) throws InterruptedException, Exception {
		
		//insererDomainesDansTable(GET_All_Domaine("https://www.marocannuaire.org/"));
		//insertVillesToDatabase("https://www.marocannuaire.org/");
		//insertActivite(GET_All_Activities(GET_All_Domaine_Url("https://www.marocannuaire.org/")));
		for(String activite:GET_All_Activities(GET_All_Domaine_Url("https://www.marocannuaire.org/"))) {	
			System.out.println("activité ======>"+activite);
			insertEntreprises(GET_All_Entreprises_Infos(activite));
		}
		Scheduler.scheduleTask();
		
	}


}