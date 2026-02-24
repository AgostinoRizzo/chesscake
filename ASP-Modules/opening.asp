%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%                                                                        %
%                     CHESS OPENING - ASP MODULE                         %
%                                                                        %
%           Given n played moves, this module returns all the            %
%           next possible moves from openings that match all             %
%           the given played moves.                                      %
%                                                                        %
%           Input facts:                                                 % 
%              - move( TURN_COUNT, ROW_FROM, COL_FROM, ROW_TO, COL_TO )  %
%                                                                        %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
% OPENING FACTS:                                                         %
%    - opening( NAME, TURN_COUNT, ROW_FROM, COL_FROM, ROW_TO, COL_TO )   %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

openingTurn( italian_game, 1, 7, 5, 5, 5 ).
openingTurn( italian_game, 2, 2, 5, 4, 5 ).
openingTurn( italian_game, 3, 8, 7, 6, 6 ).
openingTurn( italian_game, 4, 1, 2, 3, 3 ).
openingTurn( italian_game, 5, 8, 6, 5, 3 ).

openingTurn( ruy_lopez, 1, 7, 5, 5, 5 ).
openingTurn( ruy_lopez, 2, 2, 5, 4, 5 ).
openingTurn( ruy_lopez, 3, 8, 7, 6, 6 ).
openingTurn( ruy_lopez, 4, 1, 2, 3, 3 ).
openingTurn( ruy_lopez, 5, 8, 6, 4, 2 ).

openingTurn( giuoco_piano, 1, 7, 5, 5, 5 ).
openingTurn( giuoco_piano, 2, 2, 5, 4, 5 ).
openingTurn( giuoco_piano, 3, 8, 7, 6, 6 ).
openingTurn( giuoco_piano, 4, 1, 2, 3, 3 ).
openingTurn( giuoco_piano, 5, 8, 6, 5, 3 ).
openingTurn( giuoco_piano, 6, 1, 6, 4, 3 ).

openingTurn( two_knights_defense, 1, 7, 5, 5, 5 ).
openingTurn( two_knights_defense, 2, 2, 5, 4, 5 ).
openingTurn( two_knights_defense, 3, 8, 7, 6, 6 ).
openingTurn( two_knights_defense, 4, 1, 2, 3, 3 ).
openingTurn( two_knights_defense, 5, 8, 6, 5, 3 ).
openingTurn( two_knights_defense, 6, 1, 7, 3, 6 ).

openingTurn( scotch_game, 1, 7, 5, 5, 5 ).
openingTurn( scotch_game, 2, 2, 5, 4, 5 ).
openingTurn( scotch_game, 3, 8, 7, 6, 6 ).
openingTurn( scotch_game, 4, 1, 2, 3, 3 ).
openingTurn( scotch_game, 5, 7, 4, 5, 4 ).

openingTurn( london_system, 1, 7, 4, 5, 4 ).
openingTurn( london_system, 2, 2, 4, 4, 4 ).
openingTurn( london_system, 3, 8, 7, 6, 6 ).
openingTurn( london_system, 4, 1, 7, 3, 6 ).
openingTurn( london_system, 5, 8, 3, 5, 6 ).

openingTurn( torre_attack, 1, 7, 4, 5, 4 ).
openingTurn( torre_attack, 2, 2, 4, 4, 4 ).
openingTurn( torre_attack, 3, 8, 7, 6, 6 ).
openingTurn( torre_attack, 4, 1, 7, 3, 6 ).
openingTurn( torre_attack, 5, 8, 3, 4, 7 ).

openingTurn( grunfeld_defense, 1, 7, 4, 5, 4 ).
openingTurn( grunfeld_defense, 2, 1, 7, 3, 6 ).
openingTurn( grunfeld_defense, 3, 7, 3, 5, 3 ).
openingTurn( grunfeld_defense, 4, 2, 7, 3, 7 ).
openingTurn( grunfeld_defense, 5, 8, 2, 6, 3 ).
openingTurn( grunfeld_defense, 6, 2, 4, 4, 4 ).

openingTurn( queens_indian_defense, 1, 7, 4, 5, 4 ).
openingTurn( queens_indian_defense, 2, 1, 7, 3, 6 ).
openingTurn( queens_indian_defense, 3, 7, 3, 5, 3 ).
openingTurn( queens_indian_defense, 4, 2, 5, 3, 5 ).
openingTurn( queens_indian_defense, 5, 8, 7, 6, 6 ).
openingTurn( queens_indian_defense, 6, 2, 2, 3, 2 ).

openingTurn( kings_indian_defense, 1, 7, 4, 5, 4 ).
openingTurn( kings_indian_defense, 2, 1, 7, 3, 6 ).
openingTurn( kings_indian_defense, 3, 7, 3, 5, 3 ).
openingTurn( kings_indian_defense, 4, 2, 7, 3, 7 ).
openingTurn( kings_indian_defense, 5, 8, 2, 6, 3 ).
openingTurn( kings_indian_defense, 6, 1, 6, 2, 7 ).



nextTurnCount( T )  :- C=#count{ TURN_COUNT : move( TURN_COUNT, _, _, _, _ ) }, T=C+1.

opening( O )        :- openingTurn( O, _, _, _, _, _ ).
illegalOpening( O ) :- opening( O ), 
		       move( TURN_COUNT, ROW_FROM, COL_FROM, ROW_TO, COL_TO ),
		       not openingTurn( O, TURN_COUNT, ROW_FROM, COL_FROM, ROW_TO, COL_TO ).

openingMove( O, ROW_FROM, COL_FROM, ROW_TO, COL_TO ) :- openingTurn( O, TURN_COUNT, ROW_FROM, COL_FROM, ROW_TO, COL_TO ), 
							not illegalOpening( O ), 
							nextTurnCount( TURN_COUNT ).
