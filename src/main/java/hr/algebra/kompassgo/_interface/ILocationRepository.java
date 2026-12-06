package hr.algebra.kompassgo._interface;
import hr.algebra.kompassgo.model.entity.Location;

import java.util.List;

public interface ILocationRepository extends ICrud<Location, Integer>{
    List<Location> findByUserId(int userId);
}
