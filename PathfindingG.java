    import java.util.ArrayList;
import java.util.HashMap;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Stack;
import java.util.PriorityQueue;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.awt.Color;

public class PathfindingG
{
    /*public int [][]Map.grid = {{1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
    {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
    {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
    {1,0,0,0,0,0,0,0,0,0,0,0,0,1,0,1},
    {1,0,0,0,0,0,1,1,1,1,1,0,0,1,0,1},
    {1,0,0,0,0,0,0,0,0,0,1,0,0,1,0,1},
    {1,0,0,0,1,1,0,0,0,0,1,1,1,1,0,1},
    {1,0,0,0,0,1,1,0,0,0,1,0,0,0,0,1},
    {1,0,0,0,0,0,1,0,0,0,1,0,0,0,0,1},
    {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
    {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
    {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
    {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}};*/
    private static PathfindingG g;
    private static final int WALL = 1;
    private static final int EMPTY = 0;
    private static final int AGENT = 2;
    private static final int GOAL = 3;
    private int Ragent;
    private int Cagent;
    public int sr;
    public int sc;
    public Block goal;
    //private Block[] neighbours;

    public PathfindingG()
    {
        StdDraw.setCanvasSize(900,600);
        StdDraw.setYscale(0, 13);
        StdDraw.setXscale(0, 16);

        drawGrid();

        Scanner kb = new Scanner(System.in);
        System.out.println("What row on the grid [0-12] do you want the character to start at?");
        sr = kb.nextInt();

        System.out.println("What column on the grid [0-15] do you want the character to start at?");
        sc = kb.nextInt();

        while(Map.grid[sr][sc] == 1){
            System.out.println("The block you placed the character on is already occupied by an obstacle on the grid.");
            System.out.println("Please choose a different coordinate.");
            System.out.print("Row: ");
            sr = kb.nextInt();
            System.out.print("\n" + "Column: ");
            sc = kb.nextInt();
        }

        Map.grid[sr][sc] = 2;

        System.out.println("What row on the grid [0-12] do you want the target to be at?");
        int gr = kb.nextInt();

        System.out.println("What column on the grid [0-15] do you want the target to be at?");
        int gc = kb.nextInt();

        while(Map.grid[gr][gc] == 1){
            System.out.println("The block you placed the goal on is already occupied by an obstacle on the grid.");
            System.out.println("Please choose a different coordinate.");
            System.out.print("Row of goal: ");
            gr = kb.nextInt();
            System.out.print("\n" + "Column of goal: ");
            gc = kb.nextInt();
        }

        Map.grid[gr][gc] = 3;

        goal = new Block();
        goal.setCoord(gr, gc);

        drawGrid();

        System.out.println("Would you like to search in UCS, Greedy, or AStar?");
        String decision = kb.next();

        if(decision.equals("UCS") || decision.equals("Uniform Cost Search")){
            int pathcost = UCS(sr, sc, gr, gc);
            System.out.println("Total cost: " + pathcost);
        }
        else if(decision.equals("Greedy") || decision.equals("greedy")){
            System.out.println("Would you like to search using Euclidian [E] or Manhattan [M] Distance?");
            String decision2 = kb.next();
            if(decision2.equals("E")){
                int Gpathcost = greedySearch(sr, sc, gr, gc);
                System.out.println("Total cost: " + Gpathcost);
            }
            else if(decision2.equals("M")){
                int Gpathcost = greedyMSearch(sr, sc, gr, gc);
                System.out.println("Total cost: " + Gpathcost);
            }
        }
        else if(decision.equals("AStar") || decision.equals("A Star")){
            System.out.println("Would you like to search using Euclidian [E] or Manhattan [M] Distance?");
            String decision3 = kb.next();
            if(decision3.equals("E")){
                int Apathcost = AStarSearch(sr, sc, gr, gc);
                System.out.println("Total cost: " + Apathcost);
            }
            else if(decision3.equals("M")){
                int Apathcost = AStarMSearch(sr, sc, gr, gc);
                System.out.println("Total cost: " + Apathcost);
            }
        }
    }

    public int getRAgent(){
        for(int r = 0; r < 13; r++){
            for(int c = 0; c < 16; c++){
                if(Map.grid[r][c] == 2){
                    return r;
                }
            }
        }
        return -1;
    }

    public int getCAgent(){
        for(int r = 0; r < 13; r++){
            for(int c = 0; c < 16; c++){
                if(Map.grid[r][c] == 2){
                    return c;
                }
            }
        }
        return -1;
    }

    public static PathfindingG getInstance(){
        if(g == null){
            g = new PathfindingG();
        }
        return g;
    }

    public int UCS(int sr, int sc, int gr, int gc){
        Block start = new Block();
        start.setCoord(sr, sc);
        start.setCost(0);

        PriorityQueue<Block> pq = new PriorityQueue<Block>();
        ArrayList<Block> visited = new ArrayList<Block>();

        pq.add(start);
        while(!pq.isEmpty()){
            Block curr = pq.poll();

            int currR = curr.getRCoord();
            System.out.println(currR);
            int currC = curr.getCCoord();
            System.out.println(currC);
            System.out.println();

            if(currR == sr && currC == sc){
                Map.grid[currR][currC] = 2;
            }
            else{
                Map.grid[currR][currC] = 5;
                drawGrid();
                Map.grid[currR][currC] = 4;
                drawGrid();
            }

            /*Map.grid[currR][currC] = 5;
            drawGrid();
            Map.grid[currR][currC] = 4;
            drawGrid();
             */

            visited.add(curr);
            if(currR == gr && currC == gc){
                printPath(curr);
                return curr.getCost();
            }

            ArrayList<Block> neighbours = returnNeighbours(curr);

            for(Block a : neighbours){

                int cost = a.getCost();
                if(cost < 1){
                    continue;
                }
                else{
                    a.Cost = curr.Cost + cost;

                    if(!visited.contains(a) && !pq.contains(a)){
                        a.boss = curr;

                        //Block copy = next.deepCopy(next);
                        //pq.add(copy);
                        pq.add(a);
                    }
                    else if((pq.contains(a) && (a.Cost > curr.Cost) && (a.Cost > 0))){
                        a.boss = curr;

                        //pq.remove(next);
                        //pq.add(next);
                    }
                }
            }
        }
        return 0;
    }

    public int greedySearch(int sr, int sc, int gr, int gc){
        Block start = new Block();
        start.setCoord(sr, sc);
        start.setCost(start.getEuclidianDistance(goal));

        PriorityQueue<Block> pq = new PriorityQueue<Block>();
        ArrayList<Block> visited = new ArrayList<Block>();

        pq.add(start);    
        while(!pq.isEmpty()){
            Block curr = pq.poll();

            int currR = curr.getRCoord();
            System.out.println(currR);
            int currC = curr.getCCoord();
            System.out.println(currC);
            System.out.println();

            if(currR == sr && currC == sc){
                Map.grid[currR][currC] = 2;
            }
            else{
                Map.grid[currR][currC] = 5;
                drawGrid();
                Map.grid[currR][currC] = 4;
                drawGrid();
            }

            visited.add(curr);

            if(currR == gr && currC == gc){
                ArrayList<Block> path = printPath(curr);
                int totalCost = 0;
                for(Block p : path){
                    totalCost += p.Cost;
                }
                return totalCost;
                //return curr.getCost();
            }

            ArrayList<Block> neighbours = returnGNeighbours(curr);

            for(Block a : neighbours){
                if(!visited.contains(a.getCoords())){
                    if(pq.contains(a)){
                        //a.Cost = a.getEuclidianDistance(goal);
                        a.boss = curr;
                    }
                    else{
                        //a.Cost = a.getEuclidianDistance(goal);
                        a.boss = curr;

                        if(Map.grid[a.rCoord][a.cCoord] != 1){
                            pq.add(a);
                        }
                    }
                }
            }
        }
        return 0;
    }

    public int greedyMSearch(int sr, int sc, int gr, int gc){
        Block start = new Block();
        start.setCoord(sr, sc);
        start.setCost(start.getEuclidianDistance(goal));

        PriorityQueue<Block> pq = new PriorityQueue<Block>();
        ArrayList<Block> visited = new ArrayList<Block>();

        pq.add(start);    
        while(!pq.isEmpty()){
            Block curr = pq.poll();

            int currR = curr.getRCoord();
            System.out.println(currR);
            int currC = curr.getCCoord();
            System.out.println(currC);
            System.out.println();

            if(currR == sr && currC == sc){
                Map.grid[currR][currC] = 2;
            }
            else{
                Map.grid[currR][currC] = 5;
                drawGrid();
                Map.grid[currR][currC] = 4;
                drawGrid();
            }

            visited.add(curr);

            if(currR == gr && currC == gc){
                ArrayList<Block> path = printPath(curr);
                int totalCost = 0;
                for(Block p : path){
                    totalCost += p.Cost;
                }
                return totalCost;
                //return curr.getCost();
            }

            ArrayList<Block> neighbours = returnMNeighbours(curr);

            for(Block a : neighbours){
                if(!visited.contains(a.getCoords())){
                    if(pq.contains(a)){
                        //a.Cost = a.getEuclidianDistance(goal);
                        a.boss = curr;
                    }
                    else{
                        //a.Cost = a.getEuclidianDistance(goal);
                        a.boss = curr;

                        if(Map.grid[a.rCoord][a.cCoord] != 1){
                            pq.add(a);
                        }
                    }
                }
            }
        }
        return 0;
    }

    public int AStarSearch(int sr, int sc, int gr, int gc){
        Block start = new Block();
        Block goal = new Block();
        start.setCoord(sr, sc);
        goal.setCoord(gr, gc);
        start.setCost(start.getEuclidianDistance(goal));

        PriorityQueue<Block> pq = new PriorityQueue<Block>();
        ArrayList<Block> visited = new ArrayList<Block>();

        pq.add(start);   
        while(!pq.isEmpty()){
            Block curr = pq.poll();

            int currR = curr.getRCoord();
            System.out.println(currR);
            int currC = curr.getCCoord();
            System.out.println(currC);
            System.out.println();

            if(currR == sr && currC == sc){
                Map.grid[currR][currC] = 2;
            }
            else{
                Map.grid[currR][currC] = 5;
                drawGrid();
                Map.grid[currR][currC] = 4;
                drawGrid();
            }

            visited.add(curr);

            if(currR == gr && currC == gc){
                ArrayList<Block> path = printPath(curr);
                int totalCost = 0;
                for(Block p : path){
                    totalCost += p.Cost;
                }
                return totalCost;
                //return curr.getCost();
            }

            ArrayList<Block> neighbours = returnNeighbours(curr);

            for(Block a : neighbours){
                if(!visited.contains(a)){
                    if(pq.contains(a)){
                        if(a.Cost < curr.Cost + a.getEuclidianDistance(goal)){
                            continue;
                        } else {
                            a.Cost = curr.Cost + a.getEuclidianDistance(goal);
                            a.boss = curr;
                        }
                    } else{
                        a.Cost = curr.Cost + a.getEuclidianDistance(goal);
                        a.boss = curr;

                        if(Map.grid[a.rCoord][a.cCoord] != 1){
                            pq.add(a);
                        }
                    }
                }
            }
        }
        return 0;
    }

    public int AStarMSearch(int sr, int sc, int gr, int gc){
        Block start = new Block();
        Block goal = new Block();
        start.setCoord(sr, sc);
        goal.setCoord(gr, gc);
        start.setCost(start.getEuclidianDistance(goal));

        PriorityQueue<Block> pq = new PriorityQueue<Block>();
        ArrayList<Block> visited = new ArrayList<Block>();

        pq.add(start);   
        while(!pq.isEmpty()){
            Block curr = pq.poll();

            int currR = curr.getRCoord();
            System.out.println(currR);
            int currC = curr.getCCoord();
            System.out.println(currC);
            System.out.println();

            if(currR == sr && currC == sc){
                Map.grid[currR][currC] = 2;
            }
            else{
                Map.grid[currR][currC] = 5;
                drawGrid();
                Map.grid[currR][currC] = 4;
                drawGrid();
            }

            visited.add(curr);

            if(currR == gr && currC == gc){
                ArrayList<Block> path = printPath(curr);
                int totalCost = 0;
                for(Block p : path){
                    totalCost += p.Cost;
                }
                return totalCost;
                //return curr.getCost();
            }

            ArrayList<Block> neighbours = returnNeighbours(curr);

            for(Block a : neighbours){
                if(!visited.contains(a)){
                    if(pq.contains(a)){
                        if(a.Cost < curr.Cost + a.getManhattanDistance(goal)){
                            continue;
                        } else {
                            a.Cost = curr.Cost + a.getManhattanDistance(goal);
                            a.boss = curr;
                        }
                    } else{
                        a.Cost = curr.Cost + a.getManhattanDistance(goal);
                        a.boss = curr;

                        if(Map.grid[a.rCoord][a.cCoord] != 1){
                            pq.add(a);
                        }
                    }
                }
            }
        }
        return 0;
    }

    public void printGrid(){
        for(int r = 0; r < 13; r++){
            for(int c = 0; c < 16; c++){
                System.out.print(Map.grid[r][15-c]);
            }
            System.out.print("\n");
        }
    }

    public ArrayList<Block> returnNeighbours(Block other){
        ArrayList<Block> neighbours = new ArrayList<>();
        int r = other.rCoord;
        int c = other.cCoord;

        if(Map.grid[r-1][c-1] != 4 && Map.grid[r-1][c-1] != 1){
            Block block = new Block();
            block.setCoord(r-1,c-1);
            neighbours.add(block);
            block.Cost = 14;
        }

        if(Map.grid[r-1][c] != 4 && Map.grid[r-1][c] != 1){
            Block block = new Block();
            block.setCoord(r-1,c);
            neighbours.add(block);
            block.Cost = 10;
        }

        if(Map.grid[r-1][c+1] != 4 && Map.grid[r-1][c+1] != 1){
            Block block = new Block();
            block.setCoord(r-1,c+1);
            neighbours.add(block);
            block.Cost = 14;
        }

        if(Map.grid[r][c+1] != 4 && Map.grid[r][c+1] != 1){
            Block block = new Block();
            block.setCoord(r,c+1);
            neighbours.add(block);
            block.Cost = 10;
        }

        if(Map.grid[r+1][c+1] != 4 && Map.grid[r+1][c+1] != 1){
            Block block = new Block();
            block.setCoord(r+1,c+1);
            neighbours.add(block);
            block.Cost = 14;
        }

        if(Map.grid[r+1][c] != 4 && Map.grid[r+1][c] != 1){
            Block block = new Block();
            block.setCoord(r+1,c);
            neighbours.add(block);
            block.Cost = 10;
        }

        if(Map.grid[r+1][c-1] != 4 && Map.grid[r+1][c-1] != 1){
            Block block = new Block();
            block.setCoord(r+1,c-1);
            neighbours.add(block);
            block.Cost = 14;
        }

        if(Map.grid[r][c-1] != 4 && Map.grid[r][c-1] != 1){
            Block block = new Block();
            block.setCoord(r,c-1);
            neighbours.add(block);
            block.Cost = 10;
        }

        return neighbours;
    }

    public ArrayList<Block> returnGNeighbours(Block other){
        ArrayList<Block> neighbours = new ArrayList<>();
        int r = other.rCoord;
        int c = other.cCoord;

        if(Map.grid[r-1][c-1] != 4 && Map.grid[r-1][c-1] != 1){
            Block block = new Block();
            block.setCoord(r-1,c-1);
            neighbours.add(block);
            block.Cost = block.getEuclidianDistance(goal);
        }

        if(Map.grid[r-1][c] != 4 && Map.grid[r-1][c] != 1){
            Block block = new Block();
            block.setCoord(r-1,c);
            neighbours.add(block);
            block.Cost = block.getEuclidianDistance(goal);
        }

        if(Map.grid[r-1][c+1] != 4 && Map.grid[r-1][c+1] != 1){
            Block block = new Block();
            block.setCoord(r-1,c+1);
            neighbours.add(block);
            block.Cost = block.getEuclidianDistance(goal);
        }

        if(Map.grid[r][c+1] != 4 && Map.grid[r][c+1] != 1){
            Block block = new Block();
            block.setCoord(r,c+1);
            neighbours.add(block);
            block.Cost = block.getEuclidianDistance(goal);
        }

        if(Map.grid[r+1][c+1] != 4 && Map.grid[r+1][c+1] != 1){
            Block block = new Block();
            block.setCoord(r+1,c+1);
            neighbours.add(block);
            block.Cost = block.getEuclidianDistance(goal);
        }

        if(Map.grid[r+1][c] != 4 && Map.grid[r+1][c] != 1){
            Block block = new Block();
            block.setCoord(r+1,c);
            neighbours.add(block);
            block.Cost = block.getEuclidianDistance(goal);
        }

        if(Map.grid[r+1][c-1] != 4 && Map.grid[r+1][c-1] != 1){
            Block block = new Block();
            block.setCoord(r+1,c-1);
            neighbours.add(block);
            block.Cost = block.getEuclidianDistance(goal);
        }

        if(Map.grid[r][c-1] != 4 && Map.grid[r][c-1] != 1){
            Block block = new Block();
            block.setCoord(r,c-1);
            neighbours.add(block);
            block.Cost = block.getEuclidianDistance(goal);
        }

        return neighbours;
    }

    public ArrayList<Block> returnMNeighbours(Block other){
        ArrayList<Block> neighbours = new ArrayList<>();
        int r = other.rCoord;
        int c = other.cCoord;

        if(Map.grid[r-1][c-1] != 4 && Map.grid[r-1][c-1] != 1){
            Block block = new Block();
            block.setCoord(r-1,c-1);
            neighbours.add(block);
            block.Cost = block.getManhattanDistance(goal);
        }

        if(Map.grid[r-1][c] != 4 && Map.grid[r-1][c] != 1){
            Block block = new Block();
            block.setCoord(r-1,c);
            neighbours.add(block);
            block.Cost = block.getManhattanDistance(goal);
        }

        if(Map.grid[r-1][c+1] != 4 && Map.grid[r-1][c+1] != 1){
            Block block = new Block();
            block.setCoord(r-1,c+1);
            neighbours.add(block);
            block.Cost = block.getManhattanDistance(goal);
        }

        if(Map.grid[r][c+1] != 4 && Map.grid[r][c+1] != 1){
            Block block = new Block();
            block.setCoord(r,c+1);
            neighbours.add(block);
            block.Cost = block.getManhattanDistance(goal);
        }

        if(Map.grid[r+1][c+1] != 4 && Map.grid[r+1][c+1] != 1){
            Block block = new Block();
            block.setCoord(r+1,c+1);
            neighbours.add(block);
            block.Cost = block.getManhattanDistance(goal);
        }

        if(Map.grid[r+1][c] != 4 && Map.grid[r+1][c] != 1){
            Block block = new Block();
            block.setCoord(r+1,c);
            neighbours.add(block);
            block.Cost = block.getManhattanDistance(goal);
        }

        if(Map.grid[r+1][c-1] != 4 && Map.grid[r+1][c-1] != 1){
            Block block = new Block();
            block.setCoord(r+1,c-1);
            neighbours.add(block);
            block.Cost = block.getManhattanDistance(goal);
        }

        if(Map.grid[r][c-1] != 4 && Map.grid[r][c-1] != 1){
            Block block = new Block();
            block.setCoord(r,c-1);
            neighbours.add(block);
            block.Cost = block.getManhattanDistance(goal);
        }

        return neighbours;
    }

    public ArrayList<Block> printPath(Block goal){      
        ArrayList<Block> path = new ArrayList<Block>();
        for(Block b = goal; b != null; b = b.boss){
            path.add(b);
        }

        Collections.reverse(path);

        StdDraw.enableDoubleBuffering();

        //System.out.println(path);

        for(Block n : path){
            int rPosition = n.getRCoord();
            int cPosition = n.getCCoord();

            Block boss = n.getBoss();
            if(boss == null){
                System.out.println("start of path");
                Map.grid[sr][sc] = 4;
                //Map.grid[sr][sc] = 0;
                Map.grid[rPosition][cPosition] = 2;
            }
            else{
                int bossR = boss.getRCoord();
                System.out.println("BossR: " + bossR);
                int bossC = boss.getCCoord();
                System.out.println("BossC: "  + bossC);

                Map.grid[boss.getRCoord()][boss.getCCoord()] = 4;
                //Map.grid[boss.getRCoord()][boss.getCCoord()] = 0;
                Map.grid[rPosition][cPosition] = 2;
            }
            drawGrid();
        }

        return path;        
    }

    public void drawGrid(){
        StdDraw.clear();
        StdDraw.setPenColor(Color.BLACK);
        for(int r = 0; r < 13; r++){
            for(int c = 0; c < 16; c++){
                StdDraw.setPenColor(Color.BLACK);
                if(Map.grid[12-r][c] == 1){
                    StdDraw.filledSquare(c+0.5, r+0.5, 0.5);
                }
                if(Map.grid[12-r][c] == 2){
                    StdDraw.picture(c+0.5, r+0.5, "spurs.jpg", 1, 1);
                }
                if(Map.grid[12-r][c] == 3){
                    StdDraw.picture(c+0.5, r+0.5, "watch.jpg", 1, 1);
                }
                if(Map.grid[12-r][c] == 0){
                    StdDraw.square(c+0.5, r+0.5, 0.5);
                }
                if(Map.grid[12-r][c] == 4){
                    StdDraw.setPenColor(Color.RED);
                    StdDraw.filledSquare(c+0.5, r+0.5, 0.5);
                }
                if(Map.grid[12-r][c] == 5){
                    StdDraw.setPenColor(Color.BLUE);
                    StdDraw.filledSquare(c+0.5, r+0.5, 0.5);
                }
            }
        }
        StdDraw.show(10);
    }
}