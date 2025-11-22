package transport.domain.memory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import transport.domain.bootstrap.DomainModelBootstrap;
import transport.domain.companies.Company;
import transport.domain.companies.Maker;
import transport.domain.infrastructure.Gauge;
import transport.domain.infrastructure.GaugeType;
import transport.domain.infrastructure.LineSegment;
import transport.domain.infrastructure.RailLine;
import transport.domain.infrastructure.Siding;
import transport.domain.infrastructure.Station;
import transport.domain.infrastructure.StationType;
import transport.domain.infrastructure.TrackType;
import transport.domain.operations.Freight;
import transport.domain.operations.Route;
import transport.domain.operations.RouteSegment;
import transport.domain.operations.RouteStop;
import transport.domain.operations.RouteStopKind;
import transport.domain.operations.Train;
import transport.domain.rollingstock.Locomotive;
import transport.domain.rollingstock.LocomotiveGaugeCompatibility;
import transport.domain.rollingstock.LocomotiveModel;
import transport.domain.rollingstock.LocomotiveType;
import transport.domain.rollingstock.Wagon;
import transport.domain.rollingstock.WagonGaugeCompatibility;
import transport.domain.rollingstock.WagonModel;
import transport.domain.rollingstock.WagonType;

/**
 * In-memory "database" em cima do DomainModelBootstrap.
 *
 * Carrega todos os dados a partir do DomainModelBootstrap e expõe
 * métodos de leitura convenientes: findAllX, findXById, etc.
 *
 * Não usa lambdas nem streams.
 */
public class MemoryDb {

  private static final MemoryDb INSTANCE = new MemoryDb();

  private final DomainModelBootstrap bootstrap;

  private MemoryDb() {
    this.bootstrap = new DomainModelBootstrap();
  }

  public static MemoryDb getInstance() {
    return INSTANCE;
  }

  // ---------------------------------------------------------------------------
  // Company
  // ---------------------------------------------------------------------------

  public List<Company> findAllCompanies() {
    return toList(bootstrap.getCompanies());
  }

  public Company findCompanyById(long id) {
    Collection<Company> all = bootstrap.getCompanies();
    for (Company c : all) {
      if (c.getId() == id) {
        return c;
      }
    }
    return null;
  }

  public Company findCompanyByShortName(String shortName) {
    if (shortName == null) {
      return null;
    }
    Collection<Company> all = bootstrap.getCompanies();
    for (Company c : all) {
      if (c.getShortName() != null &&
          c.getShortName().equalsIgnoreCase(shortName)) {
        return c;
      }
    }
    return null;
  }

  // ---------------------------------------------------------------------------
  // Maker
  // ---------------------------------------------------------------------------

  public List<Maker> findAllMakers() {
    return toList(bootstrap.getMakers());
  }

  public Maker findMakerById(long id) {
    Collection<Maker> all = bootstrap.getMakers();
    for (Maker m : all) {
      if (m.getId() == id) {
        return m;
      }
    }
    return null;
  }

  // ---------------------------------------------------------------------------
  // GaugeType
  // ---------------------------------------------------------------------------

  public List<GaugeType> findAllGaugeTypes() {
    return toList(bootstrap.getGaugeTypes());
  }

  public GaugeType findGaugeTypeById(long id) {
    Collection<GaugeType> all = bootstrap.getGaugeTypes();
    for (GaugeType gt : all) {
      if (gt.getId() == id) {
        return gt;
      }
    }
    return null;
  }

  // ---------------------------------------------------------------------------
  // Gauge
  // ---------------------------------------------------------------------------

  public List<Gauge> findAllGauges() {
    return toList(bootstrap.getGauges());
  }

  public Gauge findGaugeById(long id) {
    Collection<Gauge> all = bootstrap.getGauges();
    for (Gauge g : all) {
      if (g.getId() == id) {
        return g;
      }
    }
    return null;
  }

  // ---------------------------------------------------------------------------
  // StationType
  // ---------------------------------------------------------------------------

  public List<StationType> findAllStationTypes() {
    return toList(bootstrap.getStationTypes());
  }

  public StationType findStationTypeById(long id) {
    Collection<StationType> all = bootstrap.getStationTypes();
    for (StationType st : all) {
      if (st.getId() == id) {
        return st;
      }
    }
    return null;
  }

  // ---------------------------------------------------------------------------
  // Station
  // ---------------------------------------------------------------------------

  public List<Station> findAllStations() {
    return toList(bootstrap.getStations());
  }

  public Station findStationById(long id) {
    Collection<Station> all = bootstrap.getStations();
    for (Station s : all) {
      if (s.getId() == id) {
        return s;
      }
    }
    return null;
  }

  public Station findStationByName(String name) {
    if (name == null) {
      return null;
    }
    Collection<Station> all = bootstrap.getStations();
    for (Station s : all) {
      if (s.getName() != null &&
          s.getName().equalsIgnoreCase(name)) {
        return s;
      }
    }
    return null;
  }

  // ---------------------------------------------------------------------------
  // TrackType
  // ---------------------------------------------------------------------------

  public List<TrackType> findAllTrackTypes() {
    return toList(bootstrap.getTrackTypes());
  }

  public TrackType findTrackTypeById(long id) {
    Collection<TrackType> all = bootstrap.getTrackTypes();
    for (TrackType t : all) {
      if (t.getId() == id) {
        return t;
      }
    }
    return null;
  }

  // ---------------------------------------------------------------------------
  // RailLine
  // ---------------------------------------------------------------------------

  public List<RailLine> findAllRailLines() {
    return toList(bootstrap.getRailLines());
  }

  public RailLine findRailLineById(long id) {
    Collection<RailLine> all = bootstrap.getRailLines();
    for (RailLine rl : all) {
      if (rl.getId() == id) {
        return rl;
      }
    }
    return null;
  }

  public List<RailLine> findRailLinesByOwnerCompanyId(long companyId) {
    Collection<RailLine> all = bootstrap.getRailLines();
    List<RailLine> result = new ArrayList<RailLine>();
    for (RailLine rl : all) {
      if (rl.getOwnerCompany() != null &&
          rl.getOwnerCompany().getId() == companyId) {
        result.add(rl);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // LineSegment
  // ---------------------------------------------------------------------------

  public List<LineSegment> findAllLineSegments() {
    return toList(bootstrap.getLineSegments());
  }

  public LineSegment findLineSegmentById(long id) {
    Collection<LineSegment> all = bootstrap.getLineSegments();
    for (LineSegment ls : all) {
      if (ls.getId() == id) {
        return ls;
      }
    }
    return null;
  }

  public List<LineSegment> findLineSegmentsByRailLineId(long railLineId) {
    Collection<LineSegment> all = bootstrap.getLineSegments();
    List<LineSegment> result = new ArrayList<LineSegment>();
    for (LineSegment ls : all) {
      if (ls.getRailLine() != null &&
          ls.getRailLine().getId() == railLineId) {
        result.add(ls);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // Siding
  // ---------------------------------------------------------------------------

  public List<Siding> findAllSidings() {
    return toList(bootstrap.getSidings());
  }

  public Siding findSidingByLineSegmentId(long lineSegmentId) {
    Collection<Siding> all = bootstrap.getSidings();
    for (Siding s : all) {
      if (s.getLineSegment() != null &&
          s.getLineSegment().getId() == lineSegmentId) {
        return s;
      }
    }
    return null;
  }

  // ---------------------------------------------------------------------------
  // WagonType
  // ---------------------------------------------------------------------------

  public List<WagonType> findAllWagonTypes() {
    return toList(bootstrap.getWagonTypes());
  }

  public WagonType findWagonTypeById(long id) {
    Collection<WagonType> all = bootstrap.getWagonTypes();
    for (WagonType t : all) {
      if (t.getId() == id) {
        return t;
      }
    }
    return null;
  }

  // ---------------------------------------------------------------------------
  // WagonModel
  // ---------------------------------------------------------------------------

  public List<WagonModel> findAllWagonModels() {
    return toList(bootstrap.getWagonModels());
  }

  public WagonModel findWagonModelById(long id) {
    Collection<WagonModel> all = bootstrap.getWagonModels();
    for (WagonModel wm : all) {
      if (wm.getId() == id) {
        return wm;
      }
    }
    return null;
  }

  public List<WagonModel> findWagonModelsByTypeId(long typeId) {
    Collection<WagonModel> all = bootstrap.getWagonModels();
    List<WagonModel> result = new ArrayList<WagonModel>();
    for (WagonModel wm : all) {
      if (wm.getType() != null &&
          wm.getType().getId() == typeId) {
        result.add(wm);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // WagonGaugeCompatibility
  // ---------------------------------------------------------------------------

  public List<WagonGaugeCompatibility> findAllWagonGaugeCompat() {
    return toList(bootstrap.getWagonGaugeCompat());
  }

  public List<WagonGaugeCompatibility> findWagonGaugeCompatByModelId(long modelId) {
    Collection<WagonGaugeCompatibility> all = bootstrap.getWagonGaugeCompat();
    List<WagonGaugeCompatibility> result = new ArrayList<WagonGaugeCompatibility>();
    for (WagonGaugeCompatibility c : all) {
      if (c.getModel() != null &&
          c.getModel().getId() == modelId) {
        result.add(c);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // Wagon
  // ---------------------------------------------------------------------------

  public List<Wagon> findAllWagons() {
    return toList(bootstrap.getWagons());
  }

  public Wagon findWagonById(long id) {
    Collection<Wagon> all = bootstrap.getWagons();
    for (Wagon w : all) {
      if (w.getId() == id) {
        return w;
      }
    }
    return null;
  }

  public List<Wagon> findWagonsByOperatorCompanyId(long companyId) {
    Collection<Wagon> all = bootstrap.getWagons();
    List<Wagon> result = new ArrayList<Wagon>();
    for (Wagon w : all) {
      if (w.getOperator() != null &&
          w.getOperator().getId() == companyId) {
        result.add(w);
      }
    }
    return result;
  }

  public List<Wagon> findWagonsByModelId(long modelId) {
    Collection<Wagon> all = bootstrap.getWagons();
    List<Wagon> result = new ArrayList<Wagon>();
    for (Wagon w : all) {
      if (w.getModel() != null &&
          w.getModel().getId() == modelId) {
        result.add(w);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // LocomotiveType
  // ---------------------------------------------------------------------------

  public List<LocomotiveType> findAllLocomotiveTypes() {
    return toList(bootstrap.getLocomotiveTypes());
  }

  public LocomotiveType findLocomotiveTypeById(long id) {
    Collection<LocomotiveType> all = bootstrap.getLocomotiveTypes();
    for (LocomotiveType t : all) {
      if (t.getId() == id) {
        return t;
      }
    }
    return null;
  }

  // ---------------------------------------------------------------------------
  // LocomotiveModel
  // ---------------------------------------------------------------------------

  public List<LocomotiveModel> findAllLocomotiveModels() {
    return toList(bootstrap.getLocomotiveModels());
  }

  public LocomotiveModel findLocomotiveModelById(long id) {
    Collection<LocomotiveModel> all = bootstrap.getLocomotiveModels();
    for (LocomotiveModel m : all) {
      if (m.getId() == id) {
        return m;
      }
    }
    return null;
  }

  public List<LocomotiveModel> findLocomotiveModelsByTypeId(long typeId) {
    Collection<LocomotiveModel> all = bootstrap.getLocomotiveModels();
    List<LocomotiveModel> result = new ArrayList<LocomotiveModel>();
    for (LocomotiveModel m : all) {
      if (m.getType() != null &&
          m.getType().getId() == typeId) {
        result.add(m);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // LocomotiveGaugeCompatibility
  // ---------------------------------------------------------------------------

  public List<LocomotiveGaugeCompatibility> findAllLocomotiveGaugeCompat() {
    return toList(bootstrap.getLocomotiveGaugeCompat());
  }

  public List<LocomotiveGaugeCompatibility> findLocomotiveGaugeCompatByModelId(long modelId) {
    Collection<LocomotiveGaugeCompatibility> all = bootstrap.getLocomotiveGaugeCompat();
    List<LocomotiveGaugeCompatibility> result = new ArrayList<LocomotiveGaugeCompatibility>();
    for (LocomotiveGaugeCompatibility c : all) {
      if (c.getModel() != null &&
          c.getModel().getId() == modelId) {
        result.add(c);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // Locomotive
  // ---------------------------------------------------------------------------

  public List<Locomotive> findAllLocomotives() {
    return toList(bootstrap.getLocomotives());
  }

  public Locomotive findLocomotiveById(long id) {
    Collection<Locomotive> all = bootstrap.getLocomotives();
    for (Locomotive l : all) {
      if (l.getId() == id) {
        return l;
      }
    }
    return null;
  }

  public List<Locomotive> findLocomotivesByOperatorCompanyId(long companyId) {
    Collection<Locomotive> all = bootstrap.getLocomotives();
    List<Locomotive> result = new ArrayList<Locomotive>();
    for (Locomotive l : all) {
      if (l.getOperator() != null &&
          l.getOperator().getId() == companyId) {
        result.add(l);
      }
    }
    return result;
  }

  public List<Locomotive> findLocomotivesByModelId(long modelId) {
    Collection<Locomotive> all = bootstrap.getLocomotives();
    List<Locomotive> result = new ArrayList<Locomotive>();
    for (Locomotive l : all) {
      if (l.getModel() != null &&
          l.getModel().getId() == modelId) {
        result.add(l);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // Route
  // ---------------------------------------------------------------------------

  public List<Route> findAllRoutes() {
    return toList(bootstrap.getRoutes());
  }

  public Route findRouteById(long id) {
    Collection<Route> all = bootstrap.getRoutes();
    for (Route r : all) {
      if (r.getId() == id) {
        return r;
      }
    }
    return null;
  }

  public List<Route> findRoutesByOperatorCompanyId(long companyId) {
    Collection<Route> all = bootstrap.getRoutes();
    List<Route> result = new ArrayList<Route>();
    for (Route r : all) {
      if (r.getOperator() != null &&
          r.getOperator().getId() == companyId) {
        result.add(r);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // RouteSegment
  // ---------------------------------------------------------------------------

  public List<RouteSegment> findAllRouteSegments() {
    return toList(bootstrap.getRouteSegments());
  }

  public List<RouteSegment> findRouteSegmentsByRouteId(long routeId) {
    Collection<RouteSegment> all = bootstrap.getRouteSegments();
    List<RouteSegment> result = new ArrayList<RouteSegment>();
    for (RouteSegment rs : all) {
      if (rs.getRoute() != null &&
          rs.getRoute().getId() == routeId) {
        result.add(rs);
      }
    }
    return result;
  }

  public List<RouteSegment> findRouteSegmentsByRailLineId(long railLineId) {
    Collection<RouteSegment> all = bootstrap.getRouteSegments();
    List<RouteSegment> result = new ArrayList<RouteSegment>();
    for (RouteSegment rs : all) {
      if (rs.getRailLine() != null &&
          rs.getRailLine().getId() == railLineId) {
        result.add(rs);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // RouteStop (Scheduled / Executed)
  // ---------------------------------------------------------------------------

  public List<RouteStop> findAllScheduledRouteStops() {
    return toList(bootstrap.getScheduledStops());
  }

  public List<RouteStop> findAllExecutedRouteStops() {
    return toList(bootstrap.getExecutedStops());
  }

  public List<RouteStop> findAllRouteStops() {
    List<RouteStop> result = new ArrayList<RouteStop>();
    List<RouteStop> sched = bootstrap.getScheduledStops();
    List<RouteStop> exec = bootstrap.getExecutedStops();

    int i;
    for (i = 0; i < sched.size(); i++) {
      result.add(sched.get(i));
    }
    for (i = 0; i < exec.size(); i++) {
      result.add(exec.get(i));
    }
    return result;
  }

  public List<RouteStop> findRouteStopsByRouteId(long routeId) {
    List<RouteStop> all = findAllRouteStops();
    List<RouteStop> result = new ArrayList<RouteStop>();
    for (RouteStop rs : all) {
      if (rs.getRoute() != null &&
          rs.getRoute().getId() == routeId) {
        result.add(rs);
      }
    }
    return result;
  }

  public List<RouteStop> findRouteStopsByKind(RouteStopKind kind) {
    if (kind == null) {
      return Collections.emptyList();
    }
    List<RouteStop> all = findAllRouteStops();
    List<RouteStop> result = new ArrayList<RouteStop>();
    for (RouteStop rs : all) {
      if (rs.getKind() == kind) {
        result.add(rs);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // Train
  // ---------------------------------------------------------------------------

  public List<Train> findAllTrains() {
    return toList(bootstrap.getTrains());
  }

  public Train findTrainById(long id) {
    Collection<Train> all = bootstrap.getTrains();
    for (Train t : all) {
      if (t.getId() == id) {
        return t;
      }
    }
    return null;
  }

  public List<Train> findTrainsByOperatorCompanyId(long companyId) {
    Collection<Train> all = bootstrap.getTrains();
    List<Train> result = new ArrayList<Train>();
    for (Train t : all) {
      if (t.getOperator() != null &&
          t.getOperator().getId() == companyId) {
        result.add(t);
      }
    }
    return result;
  }

  public List<Train> findTrainsByRouteId(long routeId) {
    Collection<Train> all = bootstrap.getTrains();
    List<Train> result = new ArrayList<Train>();
    for (Train t : all) {
      if (t.getRoute() != null &&
          t.getRoute().getId() == routeId) {
        result.add(t);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // Freight
  // ---------------------------------------------------------------------------

  public List<Freight> findAllFreights() {
    return toList(bootstrap.getFreights());
  }

  public Freight findFreightById(long id) {
    Collection<Freight> all = bootstrap.getFreights();
    for (Freight f : all) {
      if (f.getId() == id) {
        return f;
      }
    }
    return null;
  }

  public List<Freight> findFreightsByTrainId(long trainId) {
    Collection<Freight> all = bootstrap.getFreights();
    List<Freight> result = new ArrayList<Freight>();
    for (Freight f : all) {
      if (f.getTrain() != null &&
          f.getTrain().getId() == trainId) {
        result.add(f);
      }
    }
    return result;
  }

  public List<Freight> findFreightsByOperatorCompanyId(long companyId) {
    Collection<Freight> all = bootstrap.getFreights();
    List<Freight> result = new ArrayList<Freight>();
    for (Freight f : all) {
      if (f.getOperator() != null &&
          f.getOperator().getId() == companyId) {
        result.add(f);
      }
    }
    return result;
  }

  // ---------------------------------------------------------------------------
  // Helpers
  // ---------------------------------------------------------------------------

  private static <T> List<T> toList(Collection<T> collection) {
    List<T> list = new ArrayList<T>();
    if (collection == null) {
      return list;
    }
    for (T element : collection) {
      list.add(element);
    }
    return list;
  }
}
