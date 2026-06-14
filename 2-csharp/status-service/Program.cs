// ASP.NET Core entry point: registers controllers and maps routes.
var builder = WebApplication.CreateBuilder(args);

// register controllers ([ApiController] pattern)
builder.Services.AddControllers();

// Port read from the PORT environment variable, default 3000 (matches .env + Nginx upstream).
var port = Environment.GetEnvironmentVariable("PORT") ?? "3000";
builder.WebHost.UseUrls($"http://+:{port}");

var app = builder.Build();

// map the attribute-routed controllers
app.MapControllers();

app.Run();
