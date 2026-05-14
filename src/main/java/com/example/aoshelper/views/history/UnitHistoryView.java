package com.example.aoshelper.views.history;

import com.example.aoshelper.domain.UnitHistory;
import com.example.aoshelper.repository.UnitHistoryRepository;
import com.example.aoshelper.views.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

/**
 * Vaatimus: historiatiedon näyttäminen aikajanalla / listana käyttöliittymällä.
 * Vaatimus: jokaisesta entiteetin muutoksesta jää historiatieto.
 */
@Route(value = "history", layout = MainLayout.class)
@PageTitle("Historia | AoS Helper")
@PermitAll
public class UnitHistoryView extends VerticalLayout {

    public UnitHistoryView(UnitHistoryRepository historyRepository) {
        setPadding(true);
        H2 title = new H2("Yksikkömuutosten historia");
        Paragraph p = new Paragraph("Lista kaikista yksikköön kohdistuneista lisäys-, muokkaus- ja poistotapahtumista.");

        Grid<UnitHistory> grid = new Grid<>(UnitHistory.class, false);
        grid.addColumn(UnitHistory::getChangedAt).setHeader("Aika").setSortable(true).setAutoWidth(true);
        grid.addColumn(UnitHistory::getChangeType).setHeader("Tyyppi");
        grid.addColumn(UnitHistory::getUnitName).setHeader("Yksikkö");
        grid.addColumn(UnitHistory::getFactionName).setHeader("Faction");
        grid.addColumn(UnitHistory::getPointsCost).setHeader("Pisteet");
        grid.addColumn(UnitHistory::getWounds).setHeader("Wounds");
        grid.addColumn(UnitHistory::getChangedBy).setHeader("Muuttaja");
        grid.addColumn(UnitHistory::getSummary).setHeader("Tieto");
        grid.setItems(historyRepository.findAllByOrderByChangedAtDesc());
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_COMPACT);

        add(title, p, grid);
    }
}
