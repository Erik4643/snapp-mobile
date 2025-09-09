// import React from 'react'
//
// import { createNativeStackNavigator } from '@react-navigation/native-stack'
// import { AuthNavigator } from 'infrastructure/navigation/main/auth.navigation'
// import { profileNavigItems } from 'infrastructure/navigation/navigItems'
// import { screenOptions } from 'infrastructure/navigation/options'
// import { NAVIGATION } from 'src/enums/navigation.enums'
// import { useCurrentTheme } from 'src/hooks/useCurrentTheme'
// import HomeScreen from 'src/screens/HomeScreen'
//
// const Stack = createNativeStackNavigator()
//
// export const AppNavigator = () => {
//     const currentTheme = useCurrentTheme()
//
//     return (
//         <Stack.Navigator screenOptions={screenOptions(currentTheme)}>
//             <Stack.Screen
//                 name={NAVIGATION.HOME}
//                 component={HomeScreen}
//                 key={NAVIGATION.HOME}
//                 options={{ headerShown: true }}
//             />
//
//             {profileNavigItems.map(({ name, component, headerShown, showBackButton, headerTitle }: NavigationItem) => (
//                 <Stack.Screen
//                     key={name}
//                     name={name}
//                     component={component}
//                     options={{
//                         headerShown: headerShown ?? true,
//                         headerBackVisible: showBackButton ?? true,
//                         headerTitle: headerTitle ?? '',
//                     }}
//                 />
//             ))}
//             <Stack.Screen name={NAVIGATION.AUTH} component={AuthNavigator} />
//         </Stack.Navigator>
//     )
// }
//
// AppNavigator.displayName = 'AppNavigator'
