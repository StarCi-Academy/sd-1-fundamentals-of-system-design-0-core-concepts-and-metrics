/**
 * Root module — wires ConfigModule and feature modules.
 */
import {
    appConfig,
} from "./config"
import {
    Module,
} from "@nestjs/common"
import {
    ConfigModule,
} from "@nestjs/config"
import {
    StatusModule,
} from "./status"

/**
 * Root module — Manages global dependencies.
 */
@Module({
    imports: [
        ConfigModule.forRoot({
            isGlobal: true,
            load: [appConfig],
        }),
        // Status module — handles API Node
        StatusModule,
    ],
})
/**
 * Class `AppModule` — lesson lab component.
 */
export class AppModule {}
