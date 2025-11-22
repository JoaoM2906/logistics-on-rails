
package transport;
import transport.domain.operations.Train;
import transport.domain.bootstrap.DomainModelBootstrap;

public class Demo {
  public static void main(String[] args) {
    DomainModelBootstrap bootstrap = new DomainModelBootstrap();

    System.out.println("Companies: " + bootstrap.getCompanies().size());
    System.out.println("Stations: " + bootstrap.getStations().size());
    System.out.println("Rail lines: " + bootstrap.getRailLines().size());
    System.out.println("Trains: " + bootstrap.getTrains().size());
    System.out.println("Freights: " + bootstrap.getFreights().size());

    for (Train t : bootstrap.getTrains()) {
      System.out.println("Train " + t.getId() + " - " + t.getStatus());
    }
  }
}
