package api

import programs.BallFinderProgram
import programs.HotSpotSeekerProgram
import programs.LineFollowerProgram

/**
 * The one place programs are registered with the system. Each registered program shows up in the
 * "Program" dropdown and can be launched with "Run Program".
 *
 * NOTE (assignment): in the student starter this body is empty (a TODO). The programs below are the
 * reference solution's programs, registered here so the app is fully playable.
 */
object StudentPrograms {
    fun registerAll(registry: ProgramRegistry) {
        registry.register(LineFollowerProgram())
        registry.register(HotSpotSeekerProgram())
        registry.register(BallFinderProgram())
    }
}
