// import React from 'react'
//
// import { createNativeStackNavigator } from '@react-navigation/native-stack'
// import { authNavigItems } from 'infrastructure/navigation/navigItems'
// import { useCurrentTheme } from 'src/hooks/useCurrentTheme'
//
// const Stack = createNativeStackNavigator()
//
// export const AuthNavigator = () => {
//     const currentTheme = useCurrentTheme()
//
//     return (
//         <Stack.Navigator
//             screenOptions={{
//                 headerTintColor: currentTheme.text.main,
//                 headerStyle: {
//                     backgroundColor: currentTheme.backgrounds.page,
//                 },
//                 headerTitleStyle: {
//                     fontSize: 16,
//                     fontFamily: 'HKGrotesk-Regular',
//                 },
//                 headerTitleAlign: 'center',
//                 animation: 'fade_from_bottom',
//                 presentation: 'card',
//                 headerTitle: '',
//                 headerShown: false,
//             }}
//         >
//             {authNavigItems.map(({ name, component, headerShown, showBackButton, headerTitle }: NavigationItem) => (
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
//         </Stack.Navigator>
//     )
// }
