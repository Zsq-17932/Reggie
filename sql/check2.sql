select column_name, column_type, is_nullable, column_default
from information_schema.columns
where table_schema='reggie' and table_name='dish_flavor'
order by ordinal_position;

select column_name, column_type, is_nullable, column_default
from information_schema.columns
where table_schema='reggie' and table_name='dish' and column_name in ('code','sort','status');
