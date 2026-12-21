// الجزء اللي عمله عماد

import java.util.Scanner;

public class Football_Fantasy_2_corrected {
    public static void main(String[] args) {

        Main.seedData();

        int menuoption = -1;

        while (menuoption != 0) {

            System.out.println("1) Sign In  2) Sign Up  3) Admin  4) Record match  5) Ranking  0) Quit");

            menuoption = Main.readInt("your option ? ");

            if (menuoption == 1) Main.signIn(); 

            if (menuoption == 2) Main.signup();

            if (menuoption == 3) Main.adminLogin();

            if (menuoption == 4) {

                Admin.showAll();

                int firstTeamId = Main.readInt("First Team ID : ");

                int secondTeamId = Main.readInt("Second Team ID : ");

                Team firstTeam = Admin.findTeam(firstTeamId);

                Team secondTeam = Admin.findTeam(secondTeamId);

                if (firstTeamId == secondTeamId || firstTeam == null || secondTeam == null || firstTeam.league != secondTeam.league) {

                    System.out.println("Wrong teams");

                } 
                
                else {

                    int id = Main.readInt("Scorer ID (0 to finish) : ");

                    while (id != 0) {

                        Footballer f = Admin.findFootballer(id);

                        if (f != null && (f.team == firstTeam || f.team == secondTeam)) {

                            int g = Main.readInt("Goals : ");

                            if (g > 0) f.goals = f.goals + g;
                        }

                        id = Main.readInt("Scorer ID (0 to finish) : ");
                    }

                    Team[] matchTeams = {firstTeam, secondTeam};

                    for (Team t : matchTeams) {

                        for (Footballer f = t.head; f != null; f = f.next) {

                            f.points = f.points + f.goals * 5;

                            if (f.goals > 0) f.price = f.price + f.goals * 500;
                            else if (f.price > 1200) f.price = f.price - 200;
                            else if (f.price > 1000) f.price = 1000;

                            f.goals = 0;
                        }
                    }

                    System.out.println("Match recorded");
                }
            }

            if (menuoption == 5) {

                int n = 0;

                for (int i = 0; i < Player.count; i++) {
                    if (Player.all[i].squadSize >= Player.MIN_SQUAD) n++;
                }

                Player[] ranked = new Player[n];

                int k = 0;

                for (int i = 0; i < Player.count; i++) {
                    if (Player.all[i].squadSize >= Player.MIN_SQUAD) ranked[k++] = Player.all[i];
                }

                for (int i = 1; i < n; i++) {

                    Player key = ranked[i];

                    int j = i - 1;

                    while (j >= 0 && ranked[j].totalPoints() < key.totalPoints()) {

                        ranked[j + 1] = ranked[j];

                        j--;
                    }

                    ranked[j + 1] = key;
                }

                if (n == 0) System.out.println("No qualified players yet");

                for (int i = 0; i < n; i++) {

                    System.out.println((i + 1) + " - " + ranked[i].username + " - " + ranked[i].totalPoints());
                }
            }

        }
    }
}


//الجزء اللي عمله عمر

class Footballer {
    int id, price, points, goals;
    String name;
    Team team;
    Footballer next;

    void print() {
        System.out.println(id + ") " + name + " | " + team.name
                + " | Points : " + points + " | Price : " + price);
    }
}

class Team {
    int id, league;
    String name;
    Footballer head;
}

class Admin {

    static String[] leagues = {"Egyptian League"};
    static Team[] teams = new Team[20];
    static int teamsCount = 0, lastTeamId = 0, lastId = 0;

    static Team addTeam(String name, int league) {
        if (teamsCount == teams.length) {
            System.out.println("Teams list is full");
            return null;
        }
        Team t = new Team();
        t.id = ++lastTeamId;
        t.name = name;
        t.league = league;
        teams[teamsCount++] = t;
        return t;
    }

    static Team findTeam(int id) {
        for (int i = 0; i < teamsCount; i++)
            if (teams[i].id == id) return teams[i];
        return null;
    }

    static void removeTeam(Team t) {
        while (t.head != null) removeFootballer(t.head);

        int index = 0;
        while (teams[index] != t) index++;

        for (int i = index; i < teamsCount - 1; i++) teams[i] = teams[i + 1];
        teams[--teamsCount] = null;
    }

    static void addFootballer(String name, int price, Team t) {
        Footballer f = new Footballer();
        f.id = ++lastId;
        f.name = name;
        f.price = price;
        f.team = t;
        f.next = t.head;
        t.head = f;
    }

    static Footballer findFootballer(int id) {
        for (int i = 0; i < teamsCount; i++)
            for (Footballer f = teams[i].head; f != null; f = f.next)
                if (f.id == id) return f;
        return null;
    }

    static void removeFootballer(Footballer f) {
        for (int i = 0; i < Player.count; i++) Player.all[i].sell(f);

        if (f.team.head == f) {
            f.team.head = f.next;
        } 
        
        else {
            Footballer previous = f.team.head;
            while (previous.next != f) previous = previous.next;
            previous.next = f.next;
        }
    }

    static void search(String key) {
        boolean found = false;
        for (int i = 0; i < teamsCount; i++)
            for (Footballer f = teams[i].head; f != null; f = f.next)
                if (f.name.toLowerCase().contains(key.toLowerCase())) {
                    f.print();
                    found = true;
                }
        if (!found) System.out.println("No footballer found");
    }

    static void showAll() {
        showAll(0);
    }

    static void showAll(int league) {
        for (int i = 0; i < teamsCount; i++) {
            Team t = teams[i];
            if (league != 0 && t.league != league) continue;
            System.out.println("\nTeam " + t.id + ": " + t.name + " (" + leagues[t.league - 1] + ")");
            for (Footballer f = t.head; f != null; f = f.next) f.print();
        }
    }

    static boolean menu() {
        System.out.println("Admin");
        System.out.println("1) Add team  2) Update team  3) Remove team");
        System.out.println("4) Add footballer  5) Update footballer  6) Remove footballer");
        System.out.println("0) Esc");

        int option = Main.readInt("your option ? ");
        switch (option) {
            case 0 -> { return false; }
            case 1 -> addTeamFromInput();
            case 2, 3, 4 -> manageTeam(option);
            case 5, 6 -> manageFootballer(option);

            default -> System.out.println("Invalid option");
        }
        return true;
    }

    private static void addTeamFromInput() {
        addTeam(Main.readText("Name : "), 1);
    }

    private static void manageTeam(int option) {
        showAll();
        Team t = findTeam(Main.readInt("Team ID : "));
        if (t == null) {
            System.out.println("Team not found");
            return;
        }
        switch (option ) {
            case 2 -> t.name = Main.readText("New name : ");
            case 3 -> removeTeam(t);
            case 4 -> {
                String name = Main.readText("Name : ");
                int price = Main.readInt("Price : ");
                if (price <= 0) System.out.println("Price must be positive");
                else addFootballer(name, price, t);
            }
        }
    }

    private static void manageFootballer(int option) {
        showAll();
        Footballer f = findFootballer(Main.readInt("Footballer ID : "));
        if (f == null) {
            System.out.println("Footballer not found");
            return;
        }
        if (option == 5) {
            f.name = Main.readText("New name : ");
            int price = Main.readInt("New price : ");
            if (price > 0) f.price = price;
            else System.out.println("Price must be positive, old price kept");
        }
        
        else {
            removeFootballer(f);
        }
    }
}

class Player {

    static final int START_BUDGET = 100000;
    static final int MAX_SQUAD = 11;
    static final int MIN_SQUAD = 5;
    static Player[] all = new Player[50];
    static int count = 0, lastId = 0;
    int id, budget = START_BUDGET, squadSize = 0;
    String username, password;
    Footballer[] squad = new Footballer[MAX_SQUAD];

    static boolean signup(String username, String password) {
        if (count == all.length || find(username) != null) return false;
        Player p = new Player();
        p.id = ++lastId;
        p.username = username;
        p.password = password;
        all[count++] = p;
        return true;
    }

    static Player find(String username) {
        for (int i = 0; i < count; i++)
            if (all[i].username.equals(username)) return all[i];
        return null;
    }

    static Player login(String username, String password) {
        Player p = find(username);
        if (p != null && p.password.equals(password)) return p;
        return null;
    }

    int indexOf(Footballer f) {
        for (int i = 0; i < squadSize; i++)
            if (squad[i] == f) return i;
        return -1;
    }

    boolean owns(Footballer f) {
        return indexOf(f) != -1;
    }

    boolean buy(Footballer f) {
        if (owns(f) || squadSize == MAX_SQUAD || f.price > budget) return false;
        budget -= f.price;
        squad[squadSize++] = f;
        return true;
    }

    boolean sell(Footballer f) {
        int index = indexOf(f);
        if (index == -1) return false;
        budget += f.price;
        for (int i = index; i < squadSize - 1; i++) squad[i] = squad[i + 1];
        squad[--squadSize] = null;
        return true;
    }

    boolean replace(Footballer oldF, Footballer newF) {
        if (!owns(oldF) || owns(newF)) return false;
        if (budget + oldF.price < newF.price) return false;
        sell(oldF);
        buy(newF);
        return true;
    }

    int totalPoints() {
        int sum = 0;
        for (int i = 0; i < squadSize; i++) sum += squad[i].points;
        return sum;
    }


//الجزء اللي عمله شاهين

    void menu() {
        while (true) {
            System.out.println("---" + username + "| Budget : " + budget + "| points :" + totalPoints() + "---");
            System.out.println("1) Show all footballers 2) Buy 3) sell 4) replace");
            System.out.println("5) Search 6) My squad 0) Signout ");
            int option = Main.readInt("your option ? ");

            switch (option) {

                case 0 -> { return; }
                case 1 -> Admin.showAll();
                case 2 -> buyAction();
                case 3 -> sellAction();
                case 4 -> replaceAction();
                case 5 -> Admin.search(Main.readText("Name :"));
                case 6 -> showSquad();
                default -> System.out.println("Invalid option");

            }
        }
    }

    private void buyAction() {
        Admin.showAll();
        Footballer f = Admin.findFootballer(Main.readInt("Footballer ID to buy : "));
        if (f == null) {
            System.out.println("Footballer not found");
            return;
        }
        if (buy(f)) System.out.println("Bought " + f.name + ".Budget : " + budget);
        else System.out.println("Can't buy: you own him, squad is full, or budget is not enough ");
    }

    private void sellAction() {
        showSquad();
        Footballer f = Admin.findFootballer(Main.readInt("Footballer ID to sell : "));
        if (f != null && sell(f)) System.out.println("Sold " + f.name + ".Budget : " + budget);
        else System.out.println("You didn't own this footballer");

    }

    private void replaceAction() {
        showSquad();
        Footballer oldf = Admin.findFootballer(Main.readInt("ID of your footballer to replace : "));
        Admin.showAll();
        Footballer newf = Admin.findFootballer(Main.readInt("ID of the new footballer : "));
        if (oldf != null && newf != null && replace(oldf, newf))
            System.out.println("Replaced " + oldf.name + " with " + newf.name + ".Budget : " + budget);
        else System.out.println("Replaced failed (check ownership and budget).");

    }

    void showSquad() {
        System.out.println("---My squad (" + squadSize + "/" + MAX_SQUAD + ") ---");
        if (squadSize == 0) System.out.println("Empty");
        for (int i = 0; i < squadSize; i++) squad[i].print();
    }
}

class Main {
    static Scanner scanner = new Scanner(System.in);
    static final String ADMIN_USER = "omar ayman";
    static final String ADMIN_PASS = "OMAR AYM 19";
    

    static void signIn() {
        Player p = Player.login(readText("Username : "), readText("Password : "));
        if (p == null) System.out.println("Wrong username or password");
        else p.menu();
    }

    static void signup() {
        String username = readText(" your username : ");
        String password = readText(" your pass : ");
        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Username and Password can't be empty");
            return;

        }
        if (Player.signup(username, password)) {
            System.out.println("You are Ready ! Your startup budget is " + Player.START_BUDGET);

        } 
        
        else {

            System.out.println("Username already exists (or players list is full)");

        }
    }

    static void adminLogin() {
        String user = readText("Admin username : ");
        String pass = readText("Admin password : ");
        if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
            while (Admin.menu()) {}
        } 
        
        else {
            System.out.println("Wrong username or password");
        }
    }

   

    static String readText(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    static int readInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(readText(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number");
            }

        }
    }

    private static void seedTeam(String teamName, int league, String[] names, int[] prices) {
        Team t = Admin.addTeam(teamName, league);
        for (int i = 0; i < names.length; i++) Admin.addFootballer(names[i], prices[i], t);
    }

    static void seedData() {
        seedTeam("Al Ahly", 1,
                new String[]{"Mohamed El Shenawy", "Emam Ashour", "Wessam Abou Ali", "Ahmed Sayed Zizo", "Mohamed Hany"},
                new int[]{14000, 18000, 17000, 13000, 11000});
        seedTeam("Zamalek", 1,
                new String[]{"SHIKABALA", "Mahmoud Hamdy El Wensh", "Mostafa Shalaby", "Ahmed Fatouh", "Hossam Abdel Maguid"},
                new int[]{17000, 12000, 11000, 12000, 9000});
        seedTeam("Pyramids", 1,
                new String[]{"Ramadan Sobhi", "Fiston Mayele", "Mostafa Fathi", "Ibrahim Adel", "Ahmed El Shenawy"},
                new int[]{16000, 18000, 12000, 11000, 10000});

        seedTeam("Al Masry", 1,
                new String[]{"Salah Mohsen", "Mohamed Hamdy", "Ahmed Gomaa", "Mahmoud Hamada", "Ahmed Kamal"},
                new int[]{14000, 11000, 10000, 10000, 9000});
        seedTeam("Ismaily", 1,
                new String[]{"Ahmed Mostafa", "Karim Walid", "Mohamed Ibrahim", "Hamdy Fathy", "Karim Hafez"},
                new int[]{12000, 11000, 10000, 12000, 9000});
        seedTeam("Future FC", 1,
                new String[]{"OMAR AYMAN", "Ahmed BARAKAT", "MAHMOUD AHMED", "Mahmoud Marei", "Islam Issa"},
                new int[]{11000, 13000, 10000, 9000, 9000});

        for (int i = 1; i <= 5; i++) Player.signup("player" + i, "1234");
    }

}