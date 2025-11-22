package transport.demos;

import transport.domain.memory.MemoryDb;
import transport.domain.companies.Company;
import transport.domain.operations.Train;
import transport.domain.operations.Freight;

import java.util.List;

public class Demo {

  public static void main(String[] args) {
    MemoryDb db = MemoryDb.getInstance();

    System.out.println("Companies: " + db.findAllCompanies().size());
    System.out.println("Stations: " + db.findAllStations().size());
    System.out.println("Trains: " + db.findAllTrains().size());
    System.out.println("Freights: " + db.findAllFreights().size());

    Company medway = db.findCompanyByShortName("Medway");
    if (medway != null) {
      System.out.println("Medway id = " + medway.getId());

      List<Train> trains = db.findTrainsByOperatorCompanyId(medway.getId());
      System.out.println("Trains da Medway: " + trains.size());
      for (Train t : trains) {
        System.out.println("  Train " + t.getId() + " status = " + t.getStatus());
      }

      List<Freight> freights = db.findFreightsByOperatorCompanyId(medway.getId());
      System.out.println("Freights da Medway: " + freights.size());
      for (Freight f : freights) {
        System.out.println("  Freight " + f.getId() + " peso = " + f.getTotalWeightTons());
      }
    }
  }
}
