const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    // El backend usa el 8080; el front va en el 8081 (origen permitido por CORS).
    port: 8081
  }
})
