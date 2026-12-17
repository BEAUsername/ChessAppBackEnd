package org.chess.websocket.dto;

// A message coming from the browser.
// {"type":"findMatch"}
// {"type":"move","fromRow":6,"fromColumn":4,"toRow":5,"toColumn":4}
// The coordinates are Integer and not int, so a missing value is null instead of 0.
public record ClientMessage(String type,
                            Integer fromRow,
                            Integer fromColumn,
                            Integer toRow,
                            Integer toColumn) {
}