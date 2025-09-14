import io.javalin.Javalin
import io.javalin.http.Context
import kotlinx.coroutines.*
import kotlinx.coroutines.future.future
import org.slf4j.LoggerFactory
import kotlin.system.measureTimeMillis

data class User(val id: Int, val name: String)

val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

val logger = LoggerFactory.getLogger("main")

suspend fun delayedFunction() {
    println("Starting delayed function")
    delay(2000)
    println("Delayed function completed")
}

suspend fun fetchUser(): User {
    val elapsed = measureTimeMillis {
        coroutineScope {
            launch { delayedFunction() }
            launch { delayedFunction() }
            launch { delayedFunction() }
            launch { delayedFunction() }
            launch { delayedFunction() }
            launch { delayedFunction() }
            launch { delayedFunction() }
            launch { delayedFunction() }

        }
    }

    logger.info("Coroutine completed in ${elapsed}ms")
    return User(10, "stig")
}

fun handler(ctx: Context) {
    ctx.future {
        appScope.future {
            val user = fetchUser()
            ctx.json(user)
            user
        }
    }
}

fun main() {
    val app = Javalin.create().start(7000)
    app.get("/user", ::handler).events {
        it.serverStopped {
            println("stopped?")
        }
    }
    app.events {
        it.serverStopped {
            println("Server stopped?")
        }
    }
}