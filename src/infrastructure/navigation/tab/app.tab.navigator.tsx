// import React from 'react'
//
// import { BottomTabNavigationOptions, createBottomTabNavigator } from '@react-navigation/bottom-tabs'
// import { getFocusedRouteNameFromRoute, Route } from '@react-navigation/native'
// import { AppNavigator } from 'infrastructure/navigation/main/app.navigation'
// import { HistoryNavigator } from 'infrastructure/navigation/tab/history.navigation'
// import { ProfileNavigator } from 'infrastructure/navigation/tab/profile.navigator'
// import { WalletNavigator } from 'infrastructure/navigation/tab/wallet.navigator'
// import { View } from 'react-native'
// import { icons } from 'src/components/IconWrapper/data'
// import { NAVIGATION } from 'src/enums/navigation.enums'
// import TransactionScreen from 'src/screens/TransactionScreen'
//
// import IconWrapper from 'components/IconWrapper'
//
// const Tab = createBottomTabNavigator()
//
// export const AppTabNavigator = () => {
//     const isNavigationValue = (value: string): value is NAVIGATION => {
//         return (Object.values(NAVIGATION) as NAVIGATION[]).includes(value as NAVIGATION)
//     }
//
//     const shouldShowTabBar = (route: Partial<Route<string>>) => {
//         const routeName = getFocusedRouteNameFromRoute(route) ?? NAVIGATION.APP_SCREENS
//
//         if (!routeName || !isNavigationValue(routeName)) {
//             return true
//         }
//         const visibleScreens: NAVIGATION[] = [
//             NAVIGATION.APP_SCREENS,
//             NAVIGATION.HOME,
//             NAVIGATION.WALLET,
//             NAVIGATION.HISTORY,
//             NAVIGATION.TRANSACTIONS,
//             NAVIGATION.PROFILE,
//         ]
//
//         return visibleScreens.includes(routeName)
//     }
//
//     const getTabScreenOptions = (
//         route: Partial<Route<string>>,
//         iconName: keyof typeof icons,
//     ): BottomTabNavigationOptions => {
//         const showTabBar = shouldShowTabBar(route)
//
//         return {
//             headerShown: false,
//             tabBarStyle: showTabBar
//                 ? {
//                       backgroundColor: 'black',
//                       height: 100,
//                       borderTopWidth: 0,
//                       elevation: 0,
//                       shadowOpacity: 0,
//                       paddingHorizontal: 30,
//                   }
//                 : {
//                       height: 0,
//                       opacity: 0,
//                   },
//             tabBarShowLabel: false,
//             tabBarIcon: ({ focused }) => (
//                 <View
//                     style={{
//                         height: 48,
//                         width: 48,
//                         alignItems: 'center',
//                         justifyContent: 'center',
//                         marginTop: 48,
//                     }}
//                 >
//                     <View
//                         style={{
//                             height: 48,
//                             width: 48,
//                             backgroundColor: focused ? '#0948A5' : 'transparent',
//                             borderRadius: 4,
//                             alignItems: 'center',
//                             justifyContent: 'center',
//                         }}
//                     >
//                         <IconWrapper iconName={iconName} size={24} />
//                     </View>
//                 </View>
//             ),
//         }
//     }
//
//     return (
//         <Tab.Navigator initialRouteName={NAVIGATION.APP_SCREENS}>
//             <Tab.Screen
//                 name={NAVIGATION.APP_SCREENS}
//                 component={AppNavigator}
//                 options={({ route }) => getTabScreenOptions(route, 'Home')}
//             />
//             <Tab.Screen
//                 name={NAVIGATION.WALLET_SCREENS}
//                 component={WalletNavigator}
//                 options={({ route }) => getTabScreenOptions(route, 'Wallet')}
//             />
//             <Tab.Screen
//                 name={NAVIGATION.HISTORY_SCREENS}
//                 component={HistoryNavigator}
//                 options={({ route }) => getTabScreenOptions(route, 'History')}
//             />
//             <Tab.Screen
//                 name={NAVIGATION.TRANSACTIONS_SCREENS}
//                 component={TransactionScreen}
//                 options={({ route }) => getTabScreenOptions(route, 'Transactions')}
//             />
//             <Tab.Screen
//                 name={NAVIGATION.PROFILE_SCREENS}
//                 component={ProfileNavigator}
//                 options={({ route }) => getTabScreenOptions(route, 'Profile')}
//             />
//         </Tab.Navigator>
//     )
// }
//
// AppTabNavigator.displayName = 'AppTabNavigator'
