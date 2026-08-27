package edu.eci.arsw.blueprints.filters;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RedundancyFilterTest {

    private final RedundancyFilter filter = new RedundancyFilter();

    @Test
    void removesConsecutiveDuplicates() {
        Blueprint bp = new Blueprint("john", "house", List.of(
                new Point(1, 1), new Point(1, 1), new Point(2, 2), new Point(2, 2), new Point(3, 3)));

        Blueprint result = filter.apply(bp);

        assertThat(result.getPoints()).containsExactly(
                new Point(1, 1), new Point(2, 2), new Point(3, 3));
    }

    @Test
    void keepsNonConsecutiveDuplicates() {
        Blueprint bp = new Blueprint("john", "house", List.of(
                new Point(1, 1), new Point(1, 1), new Point(2, 2), new Point(1, 1)));

        Blueprint result = filter.apply(bp);

        assertThat(result.getPoints()).containsExactly(
                new Point(1, 1), new Point(2, 2), new Point(1, 1));
    }

    @Test
    void emptyPointsStaysEmpty() {
        Blueprint bp = new Blueprint("john", "house", List.of());

        Blueprint result = filter.apply(bp);

        assertThat(result.getPoints()).isEmpty();
    }
}
