import java.util.ArrayList;

/**
 * Write a description of class Block here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Block implements Comparable <Block>
{
    public int Cost;
    public int rCoord;
    public int cCoord;
    public Block boss = null;

    //public int type;

    public Block()
    {
        Cost = 0;
    }

    public int getCost(){
        return Cost;
    }

    public void setCost(int c){
        this.Cost = c;
    }

    public void setCoord(int r, int c){
        rCoord = r;
        cCoord = c;
    }
    
    public String getCoords(){
        return rCoord+""+cCoord;
    }

    public Block getBoss(){
        return boss;
    }

    public int getRCoord(){
        return rCoord;
    }

    public int getCCoord(){
        return cCoord;
    }

    public Block deepCopy(Block start){
        Block copy = new Block();
        copy.Cost = Cost;
        copy.boss = boss;
        copy.rCoord = rCoord;
        copy.cCoord = cCoord;

        return copy;
    }

    public int getEuclidianDistance(Block block){
        return (int) (10 * Math.sqrt((rCoord - block.rCoord)*(rCoord - block.rCoord) + (cCoord - block.cCoord)*(cCoord - block.cCoord)));
    }

    public int getManhattanDistance(Block block){
        return (int) (10 * Math.abs(rCoord - block.rCoord) + Math.abs(cCoord - block.cCoord));
    }

    public int compareTo(Block other){
        return Cost-other.Cost;
    }

    public String toString(){
        return "Current Cost: " + Cost + "row: " + rCoord + "col: " + cCoord;
    }
}