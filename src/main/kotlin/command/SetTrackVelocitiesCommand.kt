package command

/**
 * EXAMPLE concrete command (reference solution). Sets the robot's two track velocities and, on
 * [undo], restores whatever they were before.
 *
 * NOTE (assignment): the student starter ships NO concrete commands — students design their own
 * command set (e.g. Forward / Backward / TurnLeft / Stop, or a single parametric command like
 * this one). This class shows the shape: hold the receiver, capture prior state in [execute],
 * restore it in [undo].
 */
class SetTrackVelocitiesCommand(
    private val robot: RobotActuator,
    private val left: Double,
    private val right: Double,
) : Command {
    private var previousLeft = 0.0
    private var previousRight = 0.0

    override fun execute() {
        previousLeft = robot.leftTrackVelocity
        previousRight = robot.rightTrackVelocity
        robot.setTrackVelocities(left, right)
    }

    override fun undo() {
        robot.setTrackVelocities(previousLeft, previousRight)
    }
}
