const path = require('path')
const dotenv = require('dotenv')

dotenv.config({ path: path.resolve(__dirname, '.env') })

const appEnv = process.env.APP_ENV || 'development'
const envFile = `.env.${appEnv}`

module.exports = {
    presets: ['module:@react-native/babel-preset', '@babel/preset-typescript'],
    plugins: [
        'react-native-reanimated/plugin',
        [
            'module-resolver',
            {
                root: ['./'],
                alias: {
                    src: './src',
                    components: './src/components',
                    infrastructure: './src/infrastructure',
                    assets: './src/assets',
                    enums: './src/enums',
                    underscore: 'lodash',
                    test: './test',
                },
                extensions: ['.js', '.jsx', '.ts', '.tsx', '.json'],
            },
        ],
        [
            'module:react-native-dotenv',
            {
                moduleName: '@env',
                path: envFile,
                blocklist: null,
                allowlist: null,
                safe: false,
                allowUndefined: true,
            },
        ],
        ['@babel/plugin-transform-class-properties', { loose: true }],
        ['@babel/plugin-transform-private-methods', { loose: true }],
        ['@babel/plugin-transform-private-property-in-object', { loose: true }],
    ],
}
