// import React from 'react'
//
// import { createNativeStackNavigator } from '@react-navigation/native-stack'
// import { NAVIGATION } from 'src/enums/navigation.enums'
// import { useCurrentTheme } from 'src/hooks/useCurrentTheme'
// import WalletScreen from 'src/screens/WalletScreen'
//
// const Stack = createNativeStackNavigator()
//
// export const WalletNavigator = () => {
//     const currentTheme = useCurrentTheme()
//
//     return (
//         <Stack.Navigator
//             screenOptions={{
//                 headerShown: true,
//                 headerTintColor: currentTheme.text.main,
//                 headerStyle: {
//                     backgroundColor: currentTheme.backgrounds.page,
//                 },
//                 headerTitleStyle: {
//                     fontSize: 16,
//                     fontFamily: 'HK Grotesk',
//                 },
//                 headerTitleAlign: 'center',
//                 animation: 'fade_from_bottom',
//                 presentation: 'card',
//             }}
//         >
//             <Stack.Screen name={NAVIGATION.WALLET} component={WalletScreen} />
//         </Stack.Navigator>
//     )
// }
//
// WalletNavigator.displayName = 'WalletNavigator'
