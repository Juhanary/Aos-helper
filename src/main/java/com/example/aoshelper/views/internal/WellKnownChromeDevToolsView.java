package com.example.aoshelper.views.internal;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Silent view to handle browser-internal navigation requests to
 * .well-known/appspecific/com.chrome.devtools.json.
 * This prevents Vaadin from showing a "Route not found" error page
 * when dev tools or other browser features probe this path.
 */
@Route(".well-known/appspecific/com.chrome.devtools.json")
@AnonymousAllowed
public class WellKnownChromeDevToolsView extends Div {
    public WellKnownChromeDevToolsView() {
        setText("Internal browser request handled.");
        getStyle().set("display", "none");
    }
}
