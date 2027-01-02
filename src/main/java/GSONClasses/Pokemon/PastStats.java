package GSONClasses.Pokemon;

import GSONClasses.NamedURL;

import java.util.List;

/** Stats that a Pokemon had up to and including a generation. */
public class PastStats {
    NamedURL generation;
    List<MetaStat> stats;
}
