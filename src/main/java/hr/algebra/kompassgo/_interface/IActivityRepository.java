package hr.algebra.kompassgo._interface;

import hr.algebra.kompassgo.model.entity.Activity;

import java.util.List;

public interface IActivityRepository extends ICrud<Activity, Integer> {

    List<Activity> findByUserId(int userId);
}