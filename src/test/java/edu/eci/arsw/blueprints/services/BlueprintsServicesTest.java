package edu.eci.arsw.blueprints.services;

import edu.eci.arsw.blueprints.filters.BlueprintsFilter;
import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.persistence.BlueprintNotFoundException;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistence;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistenceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BlueprintsServicesTest {

    @Mock
    private BlueprintPersistence persistence;
    @Mock
    private BlueprintsFilter filter;

    @Test
    void getBlueprintAppliesFilter() throws BlueprintNotFoundException {
        BlueprintsServices services = new BlueprintsServices(persistence, filter);
        Blueprint raw = new Blueprint("john", "house", List.of(new Point(1, 1)));
        Blueprint filtered = new Blueprint("john", "house", List.of());
        when(persistence.getBlueprint("john", "house")).thenReturn(raw);
        when(filter.apply(raw)).thenReturn(filtered);

        Blueprint result = services.getBlueprint("john", "house");

        assertThat(result).isSameAs(filtered);
        verify(filter).apply(raw);
    }

    @Test
    void getAllBlueprintsDoesNotApplyFilter() {
        BlueprintsServices services = new BlueprintsServices(persistence, filter);
        Set<Blueprint> all = Set.of(new Blueprint("john", "house", List.of()));
        when(persistence.getAllBlueprints()).thenReturn(all);

        Set<Blueprint> result = services.getAllBlueprints();

        assertThat(result).isSameAs(all);
        verifyNoInteractions(filter);
    }

    @Test
    void getBlueprintsByAuthorDoesNotApplyFilter() throws BlueprintNotFoundException {
        BlueprintsServices services = new BlueprintsServices(persistence, filter);
        Set<Blueprint> byAuthor = Set.of(new Blueprint("john", "house", List.of()));
        when(persistence.getBlueprintsByAuthor("john")).thenReturn(byAuthor);

        Set<Blueprint> result = services.getBlueprintsByAuthor("john");

        assertThat(result).isSameAs(byAuthor);
        verifyNoInteractions(filter);
    }

    @Test
    void getBlueprintPropagatesNotFound() throws BlueprintNotFoundException {
        BlueprintsServices services = new BlueprintsServices(persistence, filter);
        when(persistence.getBlueprint("john", "missing")).thenThrow(new BlueprintNotFoundException("not found"));

        assertThatThrownBy(() -> services.getBlueprint("john", "missing"))
                .isInstanceOf(BlueprintNotFoundException.class)
                .hasMessage("not found");
    }

    @Test
    void addNewBlueprintPropagatesPersistenceException() throws BlueprintPersistenceException {
        BlueprintsServices services = new BlueprintsServices(persistence, filter);
        Blueprint bp = new Blueprint("john", "house", List.of());
        doThrow(new BlueprintPersistenceException("exists")).when(persistence).saveBlueprint(bp);

        assertThatThrownBy(() -> services.addNewBlueprint(bp))
                .isInstanceOf(BlueprintPersistenceException.class)
                .hasMessage("exists");
    }
}
