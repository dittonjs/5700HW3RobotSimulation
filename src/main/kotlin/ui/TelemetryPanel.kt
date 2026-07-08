package ui

import javafx.geometry.Insets
import javafx.scene.control.Label
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import model.Robot
import observer.Observer

/**
 * A live readout of the sensor values. Demonstrates the *consumer* side of the Observer pattern:
 * each label is driven by an [Observer] subscribed to a sensor Subject, so the panel updates when
 * (and only when) a reading changes.
 *
 * NOTE (assignment): [bindTo] is where students subscribe their observers. In the reference
 * solution it wires one observer per sensor.
 */
class TelemetryPanel : VBox(6.0) {

    private val title = styledLabel("Telemetry", 15.0, bold = true)
    private val sonar = valueLabel()
    private val temperature = valueLabel()
    private val vision = valueLabel()
    private val line = valueLabel()
    private val collision = valueLabel()

    init {
        padding = Insets(12.0)
        prefWidth = 210.0
        style = "-fx-background-color: #14171c;"
        children.addAll(
            title,
            captioned("Sonar (distance)", sonar),
            captioned("Temperature", temperature),
            captioned("Vision (color)", vision),
            captioned("Line L / C / R", line),
            captioned("Collision", collision),
        )
    }

    /** Subscribe fresh observers to the given robot's sensors (call whenever the robot is replaced). */
    fun bindTo(robot: Robot) {
        robot.sonar.subscribe(Observer { v -> sonar.text = "${v.toInt()}" })
        robot.temperature.subscribe(Observer { v -> temperature.text = "${v.toInt()}°" })
        robot.vision.subscribe(Observer { c -> vision.text = colorName(c) })
        // one observer watches the center line sensor; L/R are folded in for a compact display
        val refresh = {
            fun mark(b: Boolean?) = if (b == true) "●" else "○"
            line.text = "${mark(robot.lineLeft.reading)} ${mark(robot.lineCenter.reading)} ${mark(robot.lineRight.reading)}"
        }
        robot.lineLeft.subscribe(Observer { refresh() })
        robot.lineCenter.subscribe(Observer { refresh() })
        robot.lineRight.subscribe(Observer { refresh() })
        robot.collision.subscribe(Observer { hit -> collision.text = collisionText(hit) })

        // seed initial values
        sonar.text = "${(robot.sonar.reading ?: 0.0).toInt()}"
        temperature.text = "${(robot.temperature.reading ?: 0.0).toInt()}°"
        vision.text = colorName(robot.vision.reading)
        collision.text = collisionText(robot.collision.reading == true)
        refresh()
    }

    private fun collisionText(hit: Boolean) = if (hit) "⚠ CONTACT" else "clear"

    private fun colorName(c: Color?): String {
        if (c == null) return "—"
        return when {
            c.red > 0.55 && c.green < 0.4 && c.blue < 0.4 -> "RED"
            c.brightness > 0.75 -> "light"
            else -> "floor"
        }
    }

    private fun captioned(caption: String, value: Label): VBox =
        VBox(2.0, styledLabel(caption, 11.0, color = "#8b949e"), value)

    private fun valueLabel() = styledLabel("—", 18.0, bold = true)

    private fun styledLabel(text: String, size: Double, bold: Boolean = false, color: String = "#e6edf3"): Label =
        Label(text).apply {
            style = "-fx-font-size: ${size}px; -fx-text-fill: $color;" +
                if (bold) " -fx-font-weight: bold;" else ""
        }
}
